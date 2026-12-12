package com.javiersc.semver.settings.gradle.plugin

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.TaskOutcome

internal class MultiProjectTest : GradleTestKitTest() {

    @Test
    fun `multi project basic`() {
        gradleTestKitTest("multi-project-basic") {
            val git = Git.init().setDirectory(projectDir).call()
            git.add().addFilepattern(".").call()
            git.commit().setMessage("Initial commit").call()
            git.tag().setName("v1.0.0").call()
            git.tag().setName("o2.0.3").call()
            git.tag().setName("t4.7.5").call()
            gradlew("printSemver", stacktrace())
                .output
                .shouldContain("semver for multi-project: v1.0.0")
                .shouldContain("semver for library-one: o2.0.3")
                .shouldContain("semver for library-two: t4.7.5")
        }
    }

    @Test
    fun `multi project disabled from settings`() {
        gradleTestKitTest("multi-project-disabled") {
            val git = Git.init().setDirectory(projectDir).call()
            git.add().addFilepattern(".").call()
            git.commit().setMessage("Initial commit").call()
            git.tag().setName("1.0.0").call()
            val result: BuildResult = gradlew("printSemver", "createSemverTag", stacktrace())
            for (path in listOf(":", ":library-one:")) {
                result.task("${path}printSemver")?.outcome.shouldBe(TaskOutcome.SKIPPED)
                result.task("${path}writeSemver")?.outcome.shouldBe(TaskOutcome.SKIPPED)
                result.task("${path}createSemverTag")?.outcome.shouldBe(TaskOutcome.SKIPPED)
            }
            result.output.shouldNotContain("semver for")
            git.tagList().call().map { tag -> tag.name }.shouldBe(listOf("refs/tags/1.0.0"))
        }
    }

    @Test
    fun `multi project`() {
        gradleTestKitTest("multi-project") {
            val git = Git.init().setDirectory(projectDir).call()
            git.add().addFilepattern(".").call()
            git.commit().setMessage("Initial commit").call()
            git.tag().setName("v1.0.0").call()
            git.tag().setName("w3.1.2").call()
            git.tag().setName("o2.0.3").call()
            git.tag().setName("t4.7.5").call()
            gradlew("printSemver", stacktrace())
                .output
                .shouldContain("semver for multi-project: w3.1.2")
                .shouldContain("semver for library-one: v1.0.0")
                .shouldContain("semver for library-two: o2.0.3")
                .shouldContain("semver for library-three: t12.13.14")
        }
    }
}
