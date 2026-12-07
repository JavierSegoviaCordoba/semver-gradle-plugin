package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test

internal class GitNotAvailableTest : GradleTestKitTest() {

    @Test
    fun `git not available`() {
        gradleTestKitTest("git-not-available") {
            projectDir.generateInitialCommitAddVersionTag()
            withEnvironment(
                System.getenv().filterKeys { key: String -> !key.equals("PATH", ignoreCase = true) }
            )

            gradlew("printSemver")
                .output
                .shouldContain("Git is not available")
                .shouldContain("[undefined]")
        }
    }
}
