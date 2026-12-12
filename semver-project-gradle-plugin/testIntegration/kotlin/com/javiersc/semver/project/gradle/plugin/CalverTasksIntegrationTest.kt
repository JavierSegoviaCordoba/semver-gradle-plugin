package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.semver.project.gradle.plugin.tasks.CreateCalverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.PrintCalverTask
import com.javiersc.semver.project.gradle.plugin.tasks.PushCalverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.WriteCalverTask
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import java.io.File
import java.nio.file.Files
import java.time.Instant
import java.time.ZoneOffset.UTC
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.PersonIdent
import org.eclipse.jgit.transport.URIish
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.named

class CalverTasksIntegrationTest : GradleProjectTest() {

    @Test
    fun `given a repository without tags when calver is applied then the version is the head month`() {
        gradleProjectTest {
            initRepositoryInDecember()
            pluginManager.apply(CalverProjectPlugin::class)

            "$version".shouldStartWith("2026.12.0")
        }
    }

    @Test
    fun `given a calver project when the print and write tasks run then they use the calver names`() {
        gradleProjectTest {
            initRepositoryInDecember()
            pluginManager.apply(CalverProjectPlugin::class)
            val version = "$version"

            val writeTask: WriteCalverTask = tasks.named<WriteCalverTask>("writeCalver").get()
            writeTask.group.shouldBe("calver")
            writeTask.run()
            writeTask.calverFile.get().asFile.readLines().shouldBe(listOf(version, version))

            val printTask: PrintCalverTask = tasks.named<PrintCalverTask>("printCalver").get()
            printTask.group.shouldBe("calver")
            printTask.description.orEmpty().shouldContain("`<scheme>` is `calver`")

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
                listOf("CALVER_TAG=", "CALVER_VERSION=$version", "CALVER=$version")
            githubOutput.readLines().filter(String::isNotBlank).shouldBe(expected)
            githubEnv.readLines().filter(String::isNotBlank).shouldBe(expected)
        }
    }

    @Test
    fun `given a clean repository when the create tag task runs then it creates the calver tag`() {
        gradleProjectTest {
            initRepositoryInDecember()
            gradle.startParameter.setTaskNames(listOf("createCalverTag"))
            pluginManager.apply(CalverProjectPlugin::class)

            val createTagTask: CreateCalverTagTask =
                tasks.named<CreateCalverTagTask>("createCalverTag").get()
            createTagTask.group.shouldBe("calver")
            createTagTask.run()

            projectDir.git
                .tagList()
                .call()
                .map { tag -> tag.name }
                .shouldContain("refs/tags/2026.12.0")
        }
    }

    @Test
    fun `given a repository with a remote when the push tag task runs then it pushes the calver tag`() {
        gradleProjectTest {
            initRepositoryInDecember()
            val remoteDir: File = Files.createTempDirectory("calver-remote").toFile()
            Git.init().setBare(true).setDirectory(remoteDir).call()
            projectDir.git
                .remoteAdd()
                .setName("origin")
                .setUri(URIish(remoteDir.toURI().toURL()))
                .call()
            gradle.startParameter.setTaskNames(listOf("createCalverTag", "pushCalverTag"))
            pluginManager.apply(CalverProjectPlugin::class)

            val pushTagTask: PushCalverTagTask =
                tasks.named<PushCalverTagTask>("pushCalverTag").get()
            pushTagTask.group.shouldBe("calver")
            pushTagTask.run()

            Git.open(remoteDir)
                .tagList()
                .call()
                .map { tag -> tag.name }
                .shouldContain("refs/tags/2026.12.0")
        }
    }

    private fun File.recreate(): File = apply {
        parentFile.mkdirs()
        writeText("")
    }

    private fun Project.initRepositoryInDecember() {
        projectDir.createGitIgnore()
        Git.init().setDirectory(projectDir).call().use { git ->
            git.add().addFilepattern(".").call()
            val december = Instant.parse("2026-12-15T10:00:00Z")
            val person = PersonIdent("calver", "calver@javiersc.com", december, UTC)
            git.commit().setMessage("Initial commit").setAuthor(person).setCommitter(person).call()
        }
    }
}
