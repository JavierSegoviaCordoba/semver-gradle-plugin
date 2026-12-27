package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.nulls.shouldNotBeNull
import java.time.Instant
import java.time.ZoneOffset.UTC
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.PersonIdent
import org.gradle.testkit.runner.GradleRunner

internal class CalverTest : GradleTestKitTest() {

    private val november: Instant = Instant.parse("2026-11-20T10:00:00Z")
    private val december: Instant = Instant.parse("2026-12-15T10:00:00Z")
    private val january: Instant = Instant.parse("2027-01-10T10:00:00Z")

    @Test
    fun `calendar versions`() {
        gradleTestKitTest("calver/one-project") {
            Git.init().setDirectory(projectDir).call()
            projectDir.createGitIgnore()
            commit("Initial commit", november)

            calver("assemble")
            assertCalver("2026.11.0", Insignificant.Hash)

            calver("createCalverTag")
            assertCalver("2026.11.0")
            git.repository.exactRef("refs/tags/v2026.11.0").shouldNotBeNull()

            commit("Fix", november)
            calver("createCalverTag", "-Pcalver.stage=final")
            assertCalver("2026.11.1")

            commit("Feature", december)
            calver("assemble")
            assertCalver("2026.11.1", Insignificant.Hash)

            calver("createCalverTag", "-Pcalver.stage=alpha")
            assertCalver("2026.12.0-alpha.1")

            commit("Feature fix", december)
            calver("createCalverTag", "-Pcalver.stage=alpha")
            assertCalver("2026.12.0-alpha.2")

            commit("Release", january)
            calver("createCalverTag", "-Pcalver.stage=final")
            assertCalver("2027.1.0")
            git.repository.exactRef("refs/tags/v2027.1.0").shouldNotBeNull()
        }
    }

    private fun GradleRunner.commit(message: String, date: Instant) {
        projectDir.resolve("$message.txt").createNewFile()
        git.add().addFilepattern(".").call()
        val person = PersonIdent("calver", "calver@javiersc.com", date, UTC)
        git.commit().setMessage(message).setAuthor(person).setCommitter(person).call()
    }

    private fun GradleRunner.calver(vararg arguments: String) {
        gradlew(*arguments, "-Pcalver.tagPrefix=v")
    }

    private fun GradleRunner.assertCalver(version: String, insignificant: Insignificant? = null) {
        projectDir.assertVersion("v", version, insignificant, schemeId = "calver")
    }
}
