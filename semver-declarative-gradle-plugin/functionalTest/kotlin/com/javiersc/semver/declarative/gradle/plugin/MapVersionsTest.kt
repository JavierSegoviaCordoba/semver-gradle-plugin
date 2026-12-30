package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.gradle.plugin.utils.gradleBuild
import com.javiersc.semver.declarative.gradle.plugin.utils.gradleBuildAndFail
import com.javiersc.semver.declarative.gradle.plugin.utils.xdlSandbox
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test

internal class MapVersionsTest {

    @Test
    fun `GIVEN no rule that matches WHEN printing the version THEN it is the calculated one`() {
        printSemver().shouldContain("semver for sandbox: v1.2.3\u001B")
    }

    @Test
    fun `GIVEN a Kotlin version WHEN printing the version THEN it is in the metadata`() {
        printSemver("-PkotlinVersion=2.4.0").shouldContain("semver for sandbox: v1.2.3+2.4.0\u001B")
    }

    @Test
    fun `GIVEN two rules that match WHEN printing the version THEN the first one is applied`() {
        printSemver(
                "-PkotlinVersion=2.4.0-dev-123",
                "-Psemver.stage=snapshot",
                "-Psemver.tagPrefix=v",
            )
            .shouldContain("semver for sandbox: v1.2.4+2.4.0-dev-123-SNAPSHOT\u001B")
    }

    @Test
    fun `GIVEN a rule with every number WHEN printing the version THEN it is replaced`() {
        printSemver("-Pfixed=true").shouldContain("semver for sandbox: v7.8.9-beta.3\u001B")
    }

    @Test
    fun `GIVEN a rule with every condition WHEN printing the version THEN it is applied`() {
        gradleBuild(
                xdlSandbox("map-versions-conditions", "v1.2.3-alpha.4"),
                "printSemver",
                "-Pmapped.major=2",
                "-Pmapped.stage=beta",
                environment = mapOf("MAP_VERSION" to "true"),
            )
            .shouldContain("semver for sandbox: v2.2.3-beta.4+a-b\u001B")
    }

    @Test
    fun `GIVEN an unknown version part WHEN building THEN Gradle rejects the file`() {
        val projectDir: File =
            xdlSandbox("map-versions", "v1.2.3") { dir: File ->
                val settings: File = dir.resolve("settings.gradle.xdl")
                settings.writeText(settings.readText().replace(":major", ":mayor"))
            }

        gradleBuildAndFail(projectDir, "printSemver").shouldContain("did you mean one of ':major'")
    }
}

private fun printSemver(vararg arguments: String): String =
    gradleBuild(xdlSandbox("map-versions", "v1.2.3"), "printSemver", *arguments)
