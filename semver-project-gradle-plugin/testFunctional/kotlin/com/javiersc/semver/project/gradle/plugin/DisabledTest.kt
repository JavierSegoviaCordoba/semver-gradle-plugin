package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.gradle.api.Project
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.TaskOutcome

class DisabledTest : GradleTestKitTest() {

    @Test
    fun `disabled from the build script`() {
        gradleTestKitTest("disabled") {
            projectDir.createGitIgnore()
            val git: Git = Git.init().setDirectory(projectDir).call()
            git.add().addFilepattern(".").call()
            git.commit().setMessage("Initial commit").call()
            git.tag().setName("1.0.0").call()

            val result: BuildResult =
                gradlew("printSemver", "createSemverTag", "printProjectVersion", stacktrace())

            result.task(":printSemver")?.outcome.shouldBe(TaskOutcome.SKIPPED)
            result.task(":writeSemver")?.outcome.shouldBe(TaskOutcome.SKIPPED)
            result.task(":createSemverTag")?.outcome.shouldBe(TaskOutcome.SKIPPED)
            result.output
                .shouldContain("Project version: ${Project.DEFAULT_VERSION}")
                .shouldNotContain("semver for")
            git.tagList().call().map { tag -> tag.name }.shouldBe(listOf("refs/tags/1.0.0"))
        }
    }
}
