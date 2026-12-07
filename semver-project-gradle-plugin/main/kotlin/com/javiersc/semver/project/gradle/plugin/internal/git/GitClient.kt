package com.javiersc.semver.project.gradle.plugin.internal.git

import java.io.File
import org.gradle.process.ExecOperations

internal interface GitClient {

    val hasCommits: Boolean

    val isClean: Boolean

    val head: GitCommitInfo

    val tags: List<GitTagInfo>

    val remotes: List<String>

    fun commits(maxCount: Int): List<GitCommitInfo>

    fun createTag(name: String)

    fun pushTag(remote: String, name: String)
}

internal data class GitCommitInfo(
    val hash: String,
    val timestampEpochSecond: Long,
    val committerTimestampEpochSecond: Long,
    val message: String,
    val fullMessage: String,
)

internal data class GitTagInfo(val name: String, val refName: String, val commitHash: String)

internal class GitCliClient(private val executor: GitCommandExecutor) : GitClient {

    constructor(
        execOperations: ExecOperations,
        gitDir: File,
    ) : this(ExecOperationsGitCommandExecutor(execOperations = execOperations, gitDir = gitDir))

    override val hasCommits: Boolean
        get() =
            executor
                .execute(listOf("rev-parse", "--verify", "--quiet", "HEAD^{commit}"))
                .exitCode == 0

    override val isClean: Boolean
        get() = run("status", "--porcelain=v1", "-z", "--untracked-files=normal").isEmpty()

    override val head: GitCommitInfo
        get() = checkNotNull(log(maxCount = 1).firstOrNull()) { "There is no commit in `HEAD`" }

    override val tags: List<GitTagInfo>
        get() =
            run("for-each-ref", "--format=$TagFormat", TagsRefPrefix)
                .records(separator = LineFeed)
                .map(::parseTag)
                .filter { tag: ParsedTag -> tag.objectType == CommitObjectType }
                .map(ParsedTag::info)

    override val remotes: List<String>
        get() = run("remote").records(separator = LineFeed)

    override fun commits(maxCount: Int): List<GitCommitInfo> = log(maxCount = maxCount)

    override fun createTag(name: String) {
        run("tag", "--annotate", "--message=$name", name)
    }

    override fun pushTag(remote: String, name: String) {
        run("push", remote, "$TagsRefPrefix$name")
    }

    private fun log(maxCount: Int): List<GitCommitInfo> =
        run(
                "log",
                "--max-count=$maxCount",
                "--no-show-signature",
                "--encoding=UTF-8",
                "--format=$CommitFormat",
                "-z",
                "HEAD",
                "--",
            )
            .records(separator = Nul)
            .map(::parseCommit)

    private fun run(vararg arguments: String): String {
        val result: GitCommandResult = executor.execute(arguments.toList())
        check(result.exitCode == 0) {
            "`git ${arguments.joinToString(" ")}` failed with exit code ${result.exitCode}: " +
                result.error.trim()
        }
        return result.output
    }

    private companion object {

        fun String.records(separator: Char): List<String> = split(separator).dropLast(1)

        fun parseCommit(record: String): GitCommitInfo {
            val fields: List<String> = record.split(LineFeed, limit = CommitFieldsCount)
            check(fields.size == CommitFieldsCount) { "Unexpected `git log` record: $record" }
            val (
                hash: String,
                timestamp: String,
                committerTimestamp: String,
                message: String,
                fullMessage: String) =
                fields
            return GitCommitInfo(
                hash = hash,
                timestampEpochSecond = timestamp.toLong(),
                committerTimestampEpochSecond = committerTimestamp.toLong(),
                message = message,
                fullMessage = fullMessage,
            )
        }

        fun parseTag(record: String): ParsedTag {
            val fields: List<String> = record.split(Nul)
            check(fields.size == TagFieldsCount) { "Unexpected `git for-each-ref` record: $record" }
            val (refName: String, commitHash: String, objectType: String) = fields
            return ParsedTag(
                info =
                    GitTagInfo(
                        name = refName.removePrefix(TagsRefPrefix),
                        refName = refName,
                        commitHash = commitHash,
                    ),
                objectType = objectType,
            )
        }

        data class ParsedTag(val info: GitTagInfo, val objectType: String)

        const val Nul: Char = '\u0000'
        const val LineFeed: Char = '\n'
        const val TagsRefPrefix: String = "refs/tags/"
        const val CommitObjectType: String = "commit"
        const val CommitFieldsCount: Int = 5
        const val TagFieldsCount: Int = 3
        const val CommitFormat: String = "%H%n%at%n%ct%n%s%n%B"
        const val TagFormat: String =
            "%(refname)%00" +
                "%(if)%(*objectname)%(then)%(*objectname)%(else)%(objectname)%(end)%00" +
                "%(if)%(*objecttype)%(then)%(*objecttype)%(else)%(objecttype)%(end)"
    }
}
