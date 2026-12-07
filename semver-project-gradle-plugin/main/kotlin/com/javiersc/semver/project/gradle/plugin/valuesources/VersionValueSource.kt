package com.javiersc.semver.project.gradle.plugin.valuesources

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.project.gradle.plugin.VersionExtension
import com.javiersc.semver.project.gradle.plugin.VersionMapper
import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.calculatedVersion
import com.javiersc.semver.project.gradle.plugin.internal.checkCleanProperty
import com.javiersc.semver.project.gradle.plugin.internal.checkVersionIsHigherOrSame
import com.javiersc.semver.project.gradle.plugin.internal.commitsMaxCount
import com.javiersc.semver.project.gradle.plugin.internal.git.GitCliClient
import com.javiersc.semver.project.gradle.plugin.internal.git.GitRef
import com.javiersc.semver.project.gradle.plugin.internal.git.GitRepository
import com.javiersc.semver.project.gradle.plugin.internal.git.withGit
import com.javiersc.semver.project.gradle.plugin.internal.projectTagPrefix
import com.javiersc.semver.project.gradle.plugin.internal.scopeProperty
import com.javiersc.semver.project.gradle.plugin.internal.stageProperty
import com.javiersc.semver.project.gradle.plugin.internal.tagPrefixProperty
import com.javiersc.semver.project.gradle.plugin.versionExtension
import java.io.File
import java.time.YearMonth
import javax.inject.Inject
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import org.gradle.kotlin.dsl.of
import org.gradle.process.ExecOperations

internal abstract class VersionValueSource
@Inject
constructor(private val execOperations: ExecOperations) :
    ValueSource<String, VersionValueSource.Params> {

    override fun obtain(): String =
        withGit(gitDir = parameters.gitDir.orNull?.asFile, default = "[undefined]") { gitDir: File
            ->
            with(parameters) {
                val isSamePrefix: Boolean = tagPrefixProperty.get() == projectTagPrefix.get()

                val repository: GitRepository =
                    GitRepository(
                        client = GitCliClient(execOperations = execOperations, gitDir = gitDir),
                        maxCount = commitsMaxCount.get(),
                    )

                val lastVersionInCurrentBranch: List<String> =
                    repository
                        .versionsInCurrentBranch(projectTagPrefix.get())
                        .map(GradleVersion::toString)

                val calendar: YearMonth? =
                    if (scheme.get() == VersionScheme.Calver) repository.headCommitYearMonth
                    else null

                val lastVersion: GradleVersion =
                    repository.lastVersionInCurrentBranch(projectTagPrefix.get())
                val lastSemver: GradleVersion =
                    if (calendar != null && lastVersionInCurrentBranch.isEmpty()) {
                        calendar.initialVersion
                    } else {
                        lastVersion
                    }

                val lastVersionCommitInCurrentBranch: String? =
                    repository.lastVersionCommitInCurrentBranch(projectTagPrefix.get())?.hash

                val version: String =
                    calculatedVersion(
                        stageProperty = stageProperty.orNull.takeIf { isSamePrefix },
                        scopeProperty = scopeProperty.orNull.takeIf { isSamePrefix },
                        isCreatingSemverTag =
                            creatingSemverTag.get().takeIf { isSamePrefix } ?: false,
                        lastSemverMajorInCurrentBranch = lastSemver.major,
                        lastSemverMinorInCurrentBranch = lastSemver.minor,
                        lastSemverPatchInCurrentBranch = lastSemver.patch,
                        lastSemverStageInCurrentBranch = lastSemver.stage?.name,
                        lastSemverNumInCurrentBranch = lastSemver.stage?.num,
                        versionTagsInCurrentBranch = lastVersionInCurrentBranch,
                        clean = repository.isClean,
                        checkClean = checkClean.get(),
                        lastCommitInCurrentBranch = repository.lastCommitInCurrentBranch?.hash,
                        commitsInCurrentBranch =
                            repository.commitsInCurrentBranch.map(GitRef.Commit::hash),
                        headCommit = repository.headCommit.commit.hash,
                        lastVersionCommitInCurrentBranch = lastVersionCommitInCurrentBranch,
                        calendar = calendar,
                    )

                val gradleVersion = GradleVersion(version)
                val mappedVersion: String = versionMapper.get().map(gradleVersion)

                checkVersionIsHigherOrSame(
                    version = mappedVersion,
                    lastVersionInCurrentBranch = lastSemver,
                )

                mappedVersion
            }
        }

    internal interface Params : ValueSourceParameters {
        val scheme: Property<VersionScheme>
        val versionMapper: Property<VersionMapper>
        val gitDir: DirectoryProperty
        val commitsMaxCount: Property<Int>
        val tagPrefixProperty: Property<String>
        val projectTagPrefix: Property<String>
        val stageProperty: Property<String>
        val scopeProperty: Property<String>
        val creatingSemverTag: Property<Boolean>
        val checkClean: Property<Boolean>
    }

    companion object {

        fun register(project: Project, scheme: VersionScheme): Provider<String> =
            project.providers.of(VersionValueSource::class) { valueSourceSpec ->
                val parameters: Params = valueSourceSpec.parameters
                val extension: VersionExtension = project.versionExtension(scheme)

                parameters.scheme.set(scheme)
                parameters.versionMapper.set(extension.versionMapper)
                parameters.gitDir.set(extension.gitDir)
                val commitsMaxCount: Int =
                    project.commitsMaxCount(scheme).orNull ?: extension.commitsMaxCount.get()
                parameters.commitsMaxCount.set(commitsMaxCount)
                parameters.projectTagPrefix.set(project.projectTagPrefix(scheme).get())
                parameters.tagPrefixProperty.set(project.tagPrefixProperty(scheme).get())
                parameters.stageProperty.set(project.stageProperty(scheme).orNull)
                if (scheme == VersionScheme.Semver) {
                    parameters.scopeProperty.set(project.scopeProperty.orNull)
                }
                parameters.creatingSemverTag.set(project.isCreatingTag(scheme))
                parameters.checkClean.set(project.checkCleanProperty(scheme).get())
            }
    }
}

private val YearMonth.initialVersion: GradleVersion
    get() =
        GradleVersion(
            major = year,
            minor = monthValue,
            patch = 0,
            stageName = null,
            stageNum = null,
        )

private fun Project.isCreatingTag(scheme: VersionScheme): Boolean =
    gradle.startParameter.taskNames.any { taskName: String ->
        taskName == scheme.createTagTaskName || taskName == scheme.pushTagTaskName
    }
