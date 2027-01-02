package com.javiersc.semver.project.gradle.plugin.internal.git

import com.javiersc.semver.project.gradle.plugin.internal.semverWarningMessage
import java.io.ByteArrayOutputStream
import java.io.File
import org.gradle.process.ExecOperations
import org.gradle.process.ExecResult
import org.gradle.process.ExecSpec
import org.gradle.process.ProcessExecutionException

internal fun interface GitCommandExecutor {
    fun execute(arguments: List<String>): GitCommandResult
}

internal data class GitCommandResult(val exitCode: Int, val output: String, val error: String)

internal class ExecOperationsGitCommandExecutor(
    private val execOperations: ExecOperations,
    private val gitDir: File,
) : GitCommandExecutor {

    override fun execute(arguments: List<String>): GitCommandResult {
        val output: ByteArrayOutputStream = ByteArrayOutputStream()
        val error: ByteArrayOutputStream = ByteArrayOutputStream()
        val result: ExecResult = execOperations.exec { spec: ExecSpec ->
            spec.workingDir = gitDir.workTree
            spec.commandLine(gitCommandLine(gitDir = gitDir, arguments = arguments))
            spec.standardOutput = output
            spec.errorOutput = error
            spec.isIgnoreExitValue = true
        }
        return GitCommandResult(
            exitCode = result.exitValue,
            output = output.toString(Charsets.UTF_8),
            error = error.toString(Charsets.UTF_8),
        )
    }
}

internal inline fun <T> withGit(gitDir: File?, default: T, action: (gitDir: File) -> T): T {
    val existingGitDir: File? = gitDir?.takeIf(File::exists)
    if (existingGitDir == null) {
        semverWarningMessage("There is no git directory")
        return default
    }
    return try {
        action(existingGitDir)
    } catch (exception: ProcessExecutionException) {
        semverWarningMessage("Git is not available, ${exception.message}")
        default
    }
}

internal fun gitCommandLine(gitDir: File, arguments: List<String>): List<String> =
    listOf(
        "git",
        "--git-dir=${gitDir.absolutePath}",
        "--work-tree=${gitDir.workTree.absolutePath}",
        "--no-optional-locks",
        "-c",
        "core.longpaths=true",
    ) + arguments

private val File.workTree: File
    get() = absoluteFile.parentFile
