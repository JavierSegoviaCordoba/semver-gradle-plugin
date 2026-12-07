package com.javiersc.semver.settings.gradle.plugin

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.semver.settings.gradle.plugin.utils.createGitIgnore
import io.kotest.matchers.string.shouldContain
import java.time.Instant
import java.time.ZoneOffset.UTC
import kotlin.test.Test
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.PersonIdent

internal class CalverMultiProjectTest : GradleTestKitTest() {

    @Test
    fun `calver multi project`() {
        gradleTestKitTest("calver-multi-project") {
            val git: Git = Git.init().setDirectory(projectDir).call()
            projectDir.createGitIgnore()
            val person = PersonIdent("calver", "calver@javiersc.com", december, UTC)
            git.add().addFilepattern(".").call()
            git.commit().setMessage("Initial commit").setAuthor(person).setCommitter(person).call()
            git.tag().setName("v2026.12.0").call()

            gradlew("printCalver", stacktrace())
                .output
                .shouldContain("calver for calver-multi-project: v2026.12.0")
                .shouldContain("calver for library-one: v2026.12.0")

            gradlew("printCalver", "-Pcalver.tagPrefix=v", "-Pcalver.stage=final", stacktrace())
                .output
                .shouldContain("calver for calver-multi-project: v2026.12.1")
                .shouldContain("calver for library-one: v2026.12.1")
        }
    }

    private val december: Instant = Instant.parse("2026-12-15T10:00:00Z")
}
