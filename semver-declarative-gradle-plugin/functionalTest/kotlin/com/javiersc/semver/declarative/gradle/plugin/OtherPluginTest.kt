package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.gradle.plugin.utils.gradleBuild
import com.javiersc.semver.declarative.gradle.plugin.utils.gradleBuildAndFail
import com.javiersc.semver.declarative.gradle.plugin.utils.xdlSandbox
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test

internal class OtherPluginTest {

    @Test
    fun `GIVEN a root with HasVersioning WHEN printing the versions THEN each project has its own`() {
        val projectDir: File = xdlSandbox("other-plugin", "v1.2.3", "w4.5.6", "c2026.12.4")

        gradleBuild(projectDir, "printSemver", "printCalver")
            .shouldContain("semver for same-prefix: v1.2.3")
            .shouldContain("semver for other-prefix: w4.5.6")
            .shouldContain("calver for calendar: c2026.12.4")
    }

    @Test
    fun `GIVEN semver in the settings block of a plugin WHEN a project has semver THEN it wins`() {
        val projectDir: File =
            xdlSandbox("other-plugin", "v1.2.3", "w4.5.6") { dir: File ->
                dir.addSemverToSettings()
                dir.resolve("same-prefix/build.gradle.xdl").writeText("library {}\n")
                dir.resolve("calendar/build.gradle.xdl").writeText("library {}\n")
            }

        gradleBuild(projectDir, "printSemver")
            .shouldContain("semver for same-prefix: v1.2.3")
            .shouldContain("semver for other-prefix: w4.5.6")
    }

    @Test
    fun `GIVEN semver in settings WHEN a project disables it THEN it fails`() {
        val projectDir: File =
            xdlSandbox("other-plugin", "v1.2.3") { dir: File ->
                dir.addSemverToSettings()
                dir.resolve("same-prefix/build.gradle.xdl")
                    .writeText("library {\n  semver {\n    enabled false\n  }\n}\n")
                dir.resolve("calendar/build.gradle.xdl").writeText("library {}\n")
            }

        gradleBuildAndFail(projectDir, "printSemver")
            .shouldContain("The versioning of ':same-prefix' cannot be disabled")
    }
}

private fun File.addSemverToSettings() {
    val settings: File = resolve("settings.gradle.xdl")
    val content: String = settings.readText().trimEnd().removeSuffix("}")
    settings.writeText(
        "$content  librarySettings {\n    semver {\n      tagPrefix \"v\"\n    }\n  }\n}\n"
    )
}
