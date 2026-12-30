package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.gradle.plugin.utils.gradleBuild
import com.javiersc.semver.declarative.gradle.plugin.utils.gradleBuildAndFail
import com.javiersc.semver.declarative.gradle.plugin.utils.xdlSandbox
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test

internal class SettingsTest {

    @Test
    fun `GIVEN semver in settings WHEN printing the version THEN every project has it`() {
        val projectDir: File = xdlSandbox("semver-settings", "v1.2.3", "w4.5.6")

        gradleBuild(projectDir, "printSemver")
            .shouldContain("semver for sandbox: v1.2.3")
            .shouldContain("semver for library: v1.2.3")
    }

    @Test
    fun `GIVEN the configuration cache WHEN printing the version twice THEN it is reused`() {
        val projectDir: File = xdlSandbox("semver-settings", "v1.2.3")

        gradleBuild(projectDir, "printSemver", "--configuration-cache")
            .shouldContain("Configuration cache entry stored")
        gradleBuild(projectDir, "printSemver", "--configuration-cache")
            .shouldContain("Configuration cache entry reused")
    }

    @Test
    fun `GIVEN calver in settings WHEN printing the version THEN it is the calendar version`() {
        val projectDir: File = xdlSandbox("calver-settings", "c2026.12.4")

        gradleBuild(projectDir, "printCalver").shouldContain("calver for sandbox: c2026.12.4")
    }

    @Test
    fun `GIVEN semver disabled in settings WHEN printing the version THEN there is no task`() {
        val projectDir: File =
            xdlSandbox("semver-settings", "v1.2.3") { dir: File ->
                val settings: File = dir.resolve("settings.gradle.xdl")
                settings.writeText(settings.readText().replace("tagPrefix \"v\"", "enabled false"))
            }

        gradleBuildAndFail(projectDir, "printSemver").shouldContain("Task 'printSemver' not found")
    }
}
