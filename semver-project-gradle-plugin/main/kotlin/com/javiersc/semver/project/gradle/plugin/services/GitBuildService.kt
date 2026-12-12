package com.javiersc.semver.project.gradle.plugin.services

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.git.GitCliClient
import com.javiersc.semver.project.gradle.plugin.internal.git.GitClient
import com.javiersc.semver.project.gradle.plugin.internal.git.withGit
import com.javiersc.semver.project.gradle.plugin.internal.remoteProperty
import com.javiersc.semver.project.gradle.plugin.internal.semverMessage
import com.javiersc.semver.project.gradle.plugin.versionExtension
import java.io.File
import javax.inject.Inject
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.kotlin.dsl.registerIfAbsent
import org.gradle.process.ExecOperations

public abstract class GitBuildService
@Inject
constructor(private val execOperations: ExecOperations) :
    BuildService<GitBuildService.Params>, AutoCloseable {

    private val createdTagPrefixes: MutableSet<String> = mutableSetOf()

    private val pushedTagPrefixes: MutableSet<String> = mutableSetOf()

    internal fun createTag(tagPrefixProperty: String, projectTagPrefix: String, version: String) {
        withGitClient { client: GitClient ->
            if (tagPrefixProperty !in createdTagPrefixes && projectTagPrefix == tagPrefixProperty) {
                createdTagPrefixes.add(tagPrefixProperty)

                val schemeId: String = parameters.schemeId.get()
                check(client.isClean) {
                    "A $schemeId tag can't be created if the repo is not clean"
                }

                val versionWithTagPrefix: String = "$projectTagPrefix$version"
                client.createTag(versionWithTagPrefix)
                semverMessage("Created new $schemeId tag: $versionWithTagPrefix")
            }
        }
    }

    internal fun pushTag(tagPrefixProperty: String, projectTagPrefix: String, version: String) {
        withGitClient { client: GitClient ->
            if (tagPrefixProperty !in pushedTagPrefixes && projectTagPrefix == tagPrefixProperty) {
                pushedTagPrefixes.add(tagPrefixProperty)

                // It does nothing if the tag task already created it in this build
                createTag(tagPrefixProperty, projectTagPrefix, version)

                val remotes: List<String> = client.remotes
                val remoteProp: String? = parameters.remoteProperty.orNull
                val remote: String =
                    when {
                        remoteProp != null -> {
                            checkNotNull(
                                remotes.firstOrNull { remote: String -> remote == remoteProp }
                            ) {
                                "There is no remote with the name $remoteProp"
                            }
                        }
                        remotes.contains("origin") -> "origin"
                        else ->
                            checkNotNull(remotes.firstOrNull()) {
                                "There is no remote repositories"
                            }
                    }

                client.pushTag(remote = remote, name = "$projectTagPrefix$version")
            }
        }
    }

    private fun withGitClient(action: (GitClient) -> Unit) {
        withGit(gitDir = parameters.gitDir.orNull?.asFile, default = Unit) { gitDir: File ->
            action(GitCliClient(execOperations = execOperations, gitDir = gitDir))
        }
    }

    internal interface Params : BuildServiceParameters {
        val schemeId: Property<String>
        val gitDir: DirectoryProperty
        val remoteProperty: Property<String>
    }

    override fun close() {
        createdTagPrefixes.clear()
    }

    internal companion object {

        internal fun register(project: Project, scheme: VersionScheme): Provider<GitBuildService> =
            project.gradle.sharedServices.registerIfAbsent(
                "${scheme.id}GitTagBuildService",
                GitBuildService::class,
            ) { buildService ->
                buildService.parameters.schemeId.set(scheme.id)
                buildService.parameters.gitDir.set(project.versionExtension(scheme).gitDir)
                buildService.parameters.remoteProperty.set(project.remoteProperty(scheme))

                buildService.maxParallelUsages.set(1)
            }
    }
}
