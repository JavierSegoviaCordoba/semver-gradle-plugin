package com.javiersc.semver.project.gradle.plugin.valuesources

import com.javiersc.semver.project.gradle.plugin.Commit
import com.javiersc.semver.project.gradle.plugin.internal.git.GitCliClient
import com.javiersc.semver.project.gradle.plugin.internal.git.GitRepository
import com.javiersc.semver.project.gradle.plugin.internal.git.withGit
import java.io.File
import javax.inject.Inject
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import org.gradle.kotlin.dsl.of
import org.gradle.process.ExecOperations

internal abstract class CommitsValueSource
@Inject
constructor(private val execOperations: ExecOperations) :
    ValueSource<List<Commit>, CommitsValueSource.Params> {

    override fun obtain(): List<Commit> =
        withGit(gitDir = parameters.gitDir.orNull?.asFile, default = emptyList()) { gitDir: File ->
            val repository: GitRepository =
                GitRepository(
                    client = GitCliClient(execOperations = execOperations, gitDir = gitDir),
                    maxCount = parameters.commitsMaxCount.get(),
                )
            repository.commitsInTheCurrentBranchPublicApi
        }

    internal interface Params : ValueSourceParameters {
        val gitDir: DirectoryProperty
        val commitsMaxCount: Property<Int>
    }

    companion object {

        fun register(
            providers: ProviderFactory,
            gitDir: DirectoryProperty,
            commitsMaxCount: Provider<Int>,
        ): Provider<List<Commit>> =
            providers.of(CommitsValueSource::class) { valueSourceSpec ->
                valueSourceSpec.parameters.gitDir.set(gitDir)
                valueSourceSpec.parameters.commitsMaxCount.set(commitsMaxCount)
            }
    }
}
