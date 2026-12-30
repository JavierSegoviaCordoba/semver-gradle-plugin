package com.javiersc.semver.declarative.gradle.plugin.utils

import java.io.File
import org.gradle.testkit.runner.GradleRunner

internal fun gradleBuild(
    projectDir: File,
    vararg arguments: String,
    environment: Map<String, String> = emptyMap(),
): String = gradleRunner(projectDir, arguments.toList(), environment).build().output

internal fun gradleBuildAndFail(projectDir: File, vararg arguments: String): String =
    gradleRunner(projectDir, arguments.toList(), emptyMap()).buildAndFail().output

private fun gradleRunner(
    projectDir: File,
    arguments: List<String>,
    environment: Map<String, String>,
): GradleRunner =
    GradleRunner.create()
        .withProjectDir(projectDir)
        .withArguments(arguments)
        .withEnvironment(System.getenv() + environment)
