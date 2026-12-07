package com.javiersc.semver.project.gradle.plugin.internal.git

import java.io.File

internal fun GitRepository(gitDir: File): GitRepository =
    GitRepository(client = GitCliClient(ProcessGitCommandExecutor(gitDir)), maxCount = -1)

internal class ProcessGitCommandExecutor(private val gitDir: File) : GitCommandExecutor {

    override fun execute(arguments: List<String>): GitCommandResult {
        val errorFile: File = File.createTempFile("git-error", ".txt").apply(File::deleteOnExit)
        val process: Process =
            ProcessBuilder(gitCommandLine(gitDir = gitDir, arguments = arguments))
                .directory(gitDir.absoluteFile.parentFile)
                .redirectError(errorFile)
                .start()
        val output: String = process.inputStream.readBytes().toString(Charsets.UTF_8)
        val exitCode: Int = process.waitFor()
        return GitCommandResult(exitCode = exitCode, output = output, error = errorFile.readText())
    }
}
