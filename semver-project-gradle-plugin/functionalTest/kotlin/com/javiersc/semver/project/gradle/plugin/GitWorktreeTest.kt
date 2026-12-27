package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.semver.project.gradle.plugin.Insignificant.Hash
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.test.Test

internal class GitWorktreeTest : GradleTestKitTest() {

    @Test
    fun `linked worktree clean v1_0_0`() {
        gradleTestKitTest("git-worktree/clean v1_0_0") {
            projectDir.generateInitialCommitAddVersionTag()
            val worktreeDir: File = projectDir.resolveSibling("${projectDir.name} worktree")
            projectDir.gitCommand("worktree", "add", "-b", "feature", worktreeDir.absolutePath)
            worktreeDir.resolve(".git").isFile.shouldBe(true)

            withProjectDir(worktreeDir)
            withArgumentsFromTXT()

            build()
            worktreeDir.assertVersion("v", "1.0.0")

            worktreeDir.resolve("feature.txt").createNewFile()
            worktreeDir.gitCommand("add", ".")
            worktreeDir.gitCommand("commit", "-m", "Add feature")

            build()
            worktreeDir.assertVersion("v", "1.0.0", Hash)

            worktreeDir.gitCommand("tag", "v1.1.0")

            build()
            worktreeDir.assertVersion("v", "1.1.0")
        }
    }
}

private fun File.gitCommand(vararg arguments: String) {
    val command: List<String> =
        listOf(
            "git",
            "-c",
            "user.name=semver",
            "-c",
            "user.email=semver@example.com",
            "-c",
            "commit.gpgSign=false",
            "-c",
            "tag.gpgSign=false",
        ) + arguments
    val process: Process = ProcessBuilder(command).directory(this).inheritIO().start()
    process.waitFor().shouldBe(0)
}
