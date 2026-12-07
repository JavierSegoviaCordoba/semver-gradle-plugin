package com.javiersc.semver.project.gradle.plugin.internal.git

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import io.kotest.matchers.shouldBe
import java.io.File
import javax.inject.Inject
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.newInstance
import org.gradle.process.ExecOperations
import org.gradle.process.ExecSpec

internal class GitNotAvailableTest : GradleProjectTest() {

    @Test
    fun `git not available`() {
        gradleProjectTest {
            val project: Project = this
            val execOperations: ExecOperations =
                project.objects.newInstance<ExecOperationsHolder>().execOperations

            val version: String =
                withGit(gitDir = project.projectDir, default = "[undefined]") { gitDir: File ->
                    execOperations.exec { spec: ExecSpec ->
                        spec.workingDir = gitDir
                        spec.commandLine("semver-git-not-available")
                    }
                    "1.0.0"
                }

            version.shouldBe("[undefined]")
        }
    }
}

internal abstract class ExecOperationsHolder @Inject constructor(val execOperations: ExecOperations)
