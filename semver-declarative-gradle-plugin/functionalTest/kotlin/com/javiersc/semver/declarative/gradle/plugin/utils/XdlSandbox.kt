package com.javiersc.semver.declarative.gradle.plugin.utils

import com.javiersc.semver.project.gradle.plugin.createGitIgnore
import java.io.File
import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import org.eclipse.jgit.api.Git

private const val MAVEN_LOCAL_TEST: String = "MAVEN_LOCAL_TEST"
private const val SEMVER_VERSION: String = "SEMVER_VERSION"
private const val PLUGIN_UNDER_TEST_REPO: String = "com.autonomousapps.plugin-under-test.repo"
private const val PLUGIN_UNDER_TEST_VERSION: String = "com.autonomousapps.plugin-under-test.version"
private const val XDL_EXTENSION: String = "xdl"

internal fun xdlSandbox(
    name: String,
    vararg tags: String,
    configure: (projectDir: File) -> Unit = {},
): File {
    val resource: URL =
        checkNotNull(Thread.currentThread().contextClassLoader.getResource(name)) {
            "The sandbox '$name' does not exist"
        }
    val projectDir: File = Files.createTempDirectory(name).toFile()
    File(resource.toURI()).copyRecursively(projectDir)
    configure(projectDir)
    projectDir.replacePlaceholders()
    projectDir.commitAndTag(tags.toList())
    return projectDir
}

private fun File.replacePlaceholders() {
    val repository: String = Path.of(systemProperty(PLUGIN_UNDER_TEST_REPO)).toUri().toString()
    val version: String = systemProperty(PLUGIN_UNDER_TEST_VERSION)
    walkTopDown()
        .filter { file: File -> file.isFile && file.extension == XDL_EXTENSION }
        .forEach { file: File ->
            val content: String =
                file
                    .readText()
                    .replace(MAVEN_LOCAL_TEST, repository)
                    .replace(SEMVER_VERSION, version)
            file.writeText(content)
        }
}

private fun File.commitAndTag(tags: List<String>) {
    createGitIgnore()
    Git.init().setDirectory(this).call().use { git: Git ->
        git.add().addFilepattern(".").call()
        git.commit().setMessage("Initial commit").setSign(false).call()
        tags.forEach { tag: String -> git.tag().setName(tag).setSigned(false).call() }
    }
}

private fun systemProperty(name: String): String =
    checkNotNull(System.getProperty(name)) { "The '$name' system property is missing" }
