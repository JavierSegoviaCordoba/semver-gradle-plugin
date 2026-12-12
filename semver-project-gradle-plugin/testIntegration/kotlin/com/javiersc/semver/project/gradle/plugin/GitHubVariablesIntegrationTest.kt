package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.semver.project.gradle.plugin.tasks.PrintVersionTask
import io.kotest.matchers.shouldBe
import java.io.File
import java.time.Instant
import java.time.ZoneOffset.UTC
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.PersonIdent
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.named

/**
 * The test task points `GITHUB_OUTPUT` and `GITHUB_ENV` to the same files for every test, so the
 * tests that write to them are in this class: the methods of a class run one after the other, and
 * the classes can run in parallel.
 */
class GitHubVariablesIntegrationTest : GradleProjectTest() {

    @Test
    fun `given a semver project when the print task runs then it sets the semver variables`() {
        gradleProjectTest {
            projectDir.resolve("last-tag.txt").writeText("1.0.0\n")
            projectDir.generateInitialCommitAddVersionTagAndAddNewCommit()
            pluginManager.apply(SemverProjectPlugin::class)

            printToGitHub("printSemver", "SEMVER")
        }
    }

    @Test
    fun `given a calver project when the print task runs then it sets the calver variables`() {
        gradleProjectTest {
            projectDir.createGitIgnore()
            Git.init().setDirectory(projectDir).call().use { git ->
                git.add().addFilepattern(".").call()
                val december = Instant.parse("2026-12-15T10:00:00Z")
                val person = PersonIdent("calver", "calver@javiersc.com", december, UTC)
                git.commit()
                    .setMessage("Initial commit")
                    .setAuthor(person)
                    .setCommitter(person)
                    .call()
            }
            pluginManager.apply(CalverProjectPlugin::class)

            printToGitHub("printCalver", "CALVER")
        }
    }

    private fun Project.printToGitHub(taskName: String, variable: String) {
        val version = "$version"
        val githubOutput: File = File(System.getenv("GITHUB_OUTPUT")).recreate()
        val githubEnv: File = File(System.getenv("GITHUB_ENV")).recreate()

        val printTask: PrintVersionTask = tasks.named<PrintVersionTask>(taskName).get()
        printTask.githubOutput.set(true)
        printTask.githubOutputTag.set(true)
        printTask.githubOutputVersion.set(true)
        printTask.githubEnv.set(true)
        printTask.githubEnvTag.set(true)
        printTask.githubEnvVersion.set(true)
        printTask.run()

        val expected: List<String> =
            listOf("${variable}_TAG=", "${variable}_VERSION=$version", "$variable=$version")
        githubOutput.readLines().filter(String::isNotBlank).shouldBe(expected)
        githubEnv.readLines().filter(String::isNotBlank).shouldBe(expected)
    }

    private fun File.recreate(): File = apply {
        parentFile.mkdirs()
        writeText("")
    }
}
