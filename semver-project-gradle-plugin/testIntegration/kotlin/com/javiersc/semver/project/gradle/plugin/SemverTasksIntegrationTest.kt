package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.semver.project.gradle.plugin.tasks.CreateSemverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.PrintSemverTask
import com.javiersc.semver.project.gradle.plugin.tasks.PushSemverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.WriteSemverTask
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.transport.URIish
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.named

class SemverTasksIntegrationTest : GradleProjectTest() {

    @Test
    fun `given a semver project when the print and write tasks run then they use the semver names`() {
        gradleProjectTest {
            initRepositoryWithVersionTag()
            pluginManager.apply(SemverProjectPlugin::class)
            val version = "$version"

            val writeTask: WriteSemverTask = tasks.named<WriteSemverTask>("writeSemver").get()
            writeTask.group.shouldBe("semver")
            writeTask.run()
            writeTask.semverFile.get().asFile.readLines().shouldBe(listOf(version, version))

            val printTask: PrintSemverTask = tasks.named<PrintSemverTask>("printSemver").get()
            printTask.group.shouldBe("semver")
            printTask.description.orEmpty().shouldContain("`<scheme>` is `semver`")
            printTask.run()

            // The test task points both variables to files in its build directory
            val githubOutput: File = File(System.getenv("GITHUB_OUTPUT")).recreate()
            val githubEnv: File = File(System.getenv("GITHUB_ENV")).recreate()
            printTask.githubOutput.set(true)
            printTask.githubOutputTag.set(true)
            printTask.githubOutputVersion.set(true)
            printTask.githubEnv.set(true)
            printTask.githubEnvTag.set(true)
            printTask.githubEnvVersion.set(true)
            printTask.run()

            val expected: List<String> =
                listOf("SEMVER_TAG=", "SEMVER_VERSION=$version", "SEMVER=$version")
            githubOutput.readLines().filter(String::isNotBlank).shouldBe(expected)
            githubEnv.readLines().filter(String::isNotBlank).shouldBe(expected)
        }
    }

    @Test
    fun `given a clean repository when the create tag task runs then it creates the semver tag`() {
        gradleProjectTest {
            initRepositoryWithVersionTag()
            pluginManager.apply(SemverProjectPlugin::class)
            val version = "$version"

            val createTagTask: CreateSemverTagTask =
                tasks.named<CreateSemverTagTask>("createSemverTag").get()
            createTagTask.group.shouldBe("semver")
            createTagTask.run()

            projectDir.git
                .tagList()
                .call()
                .map { tag -> tag.name }
                .shouldContain("refs/tags/$version")
        }
    }

    @Test
    fun `given a repository with a remote when the push tag task runs then it pushes the semver tag`() {
        gradleProjectTest {
            initRepositoryWithVersionTag()
            val remoteDir: File = Files.createTempDirectory("semver-remote").toFile()
            Git.init().setBare(true).setDirectory(remoteDir).call()
            projectDir.git
                .remoteAdd()
                .setName("origin")
                .setUri(URIish(remoteDir.toURI().toURL()))
                .call()
            pluginManager.apply(SemverProjectPlugin::class)
            val version = "$version"

            val pushTagTask: PushSemverTagTask =
                tasks.named<PushSemverTagTask>("pushSemverTag").get()
            pushTagTask.group.shouldBe("semver")
            pushTagTask.run()

            Git.open(remoteDir)
                .tagList()
                .call()
                .map { tag -> tag.name }
                .shouldContain("refs/tags/$version")
        }
    }

    private fun File.recreate(): File = apply {
        parentFile.mkdirs()
        writeText("")
    }

    private fun Project.initRepositoryWithVersionTag() {
        projectDir.resolve("last-tag.txt").writeText("1.0.0\n")
        projectDir.generateInitialCommitAddVersionTagAndAddNewCommit()
    }
}
