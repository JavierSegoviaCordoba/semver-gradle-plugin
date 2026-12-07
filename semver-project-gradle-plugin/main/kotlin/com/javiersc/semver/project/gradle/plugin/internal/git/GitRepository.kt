package com.javiersc.semver.project.gradle.plugin.internal.git

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.project.gradle.plugin.Commit
import com.javiersc.semver.project.gradle.plugin.Tag
import com.javiersc.semver.project.gradle.plugin.internal.InitialVersion
import com.javiersc.semver.project.gradle.plugin.internal.semverWarningMessage
import com.javiersc.semver.project.gradle.plugin.internal.warningLastVersionIsNotHigherVersion
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset.UTC

internal class GitRepository(private val client: GitClient, private val maxCount: Int) {

    private val hasCommits: Boolean by lazy {
        client.hasCommits.also { hasCommits: Boolean ->
            if (!hasCommits) semverWarningMessage(NoCommitsMessage)
        }
    }

    internal val isClean: Boolean by lazy { client.isClean }

    private val head: GitCommitInfo by lazy {
        check(hasCommits) { NoCommitsMessage }
        client.head
    }

    internal val headCommit: GitRef.Head by lazy { GitRef.Head(head.toGitRefCommit()) }

    internal val headCommitYearMonth: YearMonth by lazy {
        YearMonth.from(Instant.ofEpochSecond(head.committerTimestampEpochSecond).atZone(UTC))
    }

    private val commitsInCurrentBranchInfo: List<GitCommitInfo> by lazy {
        if (hasCommits) client.commits(maxCount) else emptyList()
    }

    private val tagsInRepo: List<GitTagInfo> by lazy { client.tags }

    internal val commitsInCurrentBranch: List<GitRef.Commit> by lazy {
        commitsInCurrentBranchInfo.map(GitCommitInfo::toGitRefCommit)
    }

    internal val commitsInCurrentBranchHash: List<String> by lazy {
        commitsInCurrentBranch.map(GitRef.Commit::hash)
    }

    internal val lastCommitInCurrentBranch: GitRef.Commit? by lazy {
        commitsInCurrentBranch.firstOrNull()
    }

    internal val tagsInCurrentBranch: List<GitRef.Tag> by lazy {
        val commitsByHash: Map<String, GitRef.Commit> =
            commitsInCurrentBranch.associateBy(GitRef.Commit::hash)
        tagsInRepo.mapNotNull { tag: GitTagInfo ->
            commitsByHash[tag.commitHash]?.let { commit: GitRef.Commit ->
                GitRef.Tag(name = tag.name, refName = tag.refName, commit = commit)
            }
        }
    }

    internal val commitsInTheCurrentBranchPublicApi: List<Commit> by lazy {
        val tagsByCommitHash: Map<String, List<Tag>> =
            tagsInCurrentBranch.groupBy(
                keySelector = { tag: GitRef.Tag -> tag.commit.hash },
                valueTransform = { tag: GitRef.Tag -> Tag(name = tag.name, refName = tag.refName) },
            )
        commitsInCurrentBranchInfo.map { commit: GitCommitInfo ->
            Commit(
                message = commit.message,
                fullMessage = commit.fullMessage,
                hash = commit.hash,
                timestampEpochSecond = commit.timestampEpochSecond,
                tags = tagsByCommitHash[commit.hash].orEmpty(),
            )
        }
    }

    internal fun lastVersionCommitInCurrentBranch(tagPrefix: String): GitRef.Commit? =
        lastVersionTagInCurrentBranch(tagPrefix)?.commit

    internal fun tagsInCurrentCommit(hash: String): List<GitRef.Tag> =
        tagsInCurrentBranch.filter { tag: GitRef.Tag ->
            tag.commit.hash == hash
        }

    internal fun versionTagsInCurrentCommit(hash: String, tagPrefix: String): List<GitRef.Tag> =
        tagsInCurrentCommit(hash).filter { tag: GitRef.Tag -> tag.isVersion(tagPrefix) }

    internal fun versionTagsInCurrentBranch(tagPrefix: String): List<GitRef.Tag> =
        tagsInCurrentBranch.filter { tag: GitRef.Tag ->
            tag.isVersion(tagPrefix)
        }

    internal fun versionsInCurrentBranch(tagPrefix: String): List<GradleVersion> =
        versionTagsInCurrentBranch(tagPrefix).mapNotNull { tag: GitRef.Tag ->
            GradleVersion.safe(tag.name.removePrefix(tagPrefix)).getOrNull()
        }

    internal fun versionTagsSortedBySemver(tagPrefix: String): List<GitRef.Tag> =
        versionTagsInCurrentBranch(tagPrefix).sortedBy { tag: GitRef.Tag ->
            GradleVersion.safe(tag.name.removePrefix(tagPrefix)).getOrNull()
        }

    internal fun versionTagsInCurrentBranchSortedByTimelineOrSemverOrder(
        tagPrefix: String
    ): List<GitRef.Tag> {
        val commitsByHash: Map<String, Int> =
            commitsInCurrentBranchHash.withIndex().associate { indexedHash: IndexedValue<String> ->
                indexedHash.value to indexedHash.index
            }

        return versionTagsSortedBySemver(tagPrefix).sortedByDescending { tag: GitRef.Tag ->
            commitsByHash[tag.commit.hash]
        }
    }

    internal fun lastVersionTagInCurrentBranch(tagPrefix: String): GitRef.Tag? =
        versionTagsInCurrentBranchSortedByTimelineOrSemverOrder(tagPrefix).lastOrNull()

    internal fun lastVersionInCurrentBranch(
        tagPrefix: String,
        isWarningLastVersionIsNotHigherVersion: (Boolean) -> Unit = {},
    ): GradleVersion =
        versionTagsInCurrentCommit(headCommit.commit.hash, tagPrefix).lastResultVersion(tagPrefix)
            ?: lastVersionTagInCurrentBranch(tagPrefix)?.name?.removePrefix(tagPrefix).run {
                if (this != null) {
                    val lastVersion: GradleVersion? = GradleVersion.safe(this).getOrNull()
                    val higherVersion: GradleVersion? =
                        versionsInCurrentBranch(tagPrefix).firstOrNull()

                    if (
                        lastVersion != null && higherVersion != null && higherVersion > lastVersion
                    ) {
                        isWarningLastVersionIsNotHigherVersion(true)
                        warningLastVersionIsNotHigherVersion(lastVersion, higherVersion)
                    }

                    lastVersion
                } else null
            }
            ?: InitialVersion

    private fun GitRef.Tag.isVersion(tagPrefix: String): Boolean =
        name.startsWith(tagPrefix) && GradleVersion.safe(name.removePrefix(tagPrefix)).isSuccess

    private fun List<GitRef.Tag>.lastResultVersion(tagPrefix: String): GradleVersion? =
        asSequence()
            .filter { tag: GitRef.Tag -> tag.name.startsWith(tagPrefix) }
            .map { tag: GitRef.Tag -> tag.name.substringAfter(tagPrefix) }
            .map(GradleVersion.Companion::safe)
            .mapNotNull(Result<GradleVersion>::getOrNull)
            .toList()
            .run { maxOrNull() }

    private companion object {
        const val NoCommitsMessage: String = "semver plugin can't work if there are no commits"
    }
}

internal fun commitsBetweenTwoCommitsIncludingLastExcludingFirst(
    fromCommit: String?,
    toCommit: String?,
    commitsInCurrentBranch: List<String>,
): List<String> {
    val to: Int = commitsInCurrentBranch.indexOf(toCommit)
    val from: Int = commitsInCurrentBranch.indexOf(fromCommit)

    return when {
        (to == -1 || from == -1) -> emptyList()
        to > from -> commitsInCurrentBranch.subList(from, to)
        else -> commitsInCurrentBranch.subList(to, from)
    }
}

private fun GitCommitInfo.toGitRefCommit(): GitRef.Commit =
    GitRef.Commit(message = message, fullMessage = fullMessage, hash = hash)
