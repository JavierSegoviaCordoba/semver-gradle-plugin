package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.gradle.project.extensions.isRootProject
import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.logOnlyOnRootProject
import com.javiersc.semver.project.gradle.plugin.internal.projectTagPrefix
import com.javiersc.semver.project.gradle.plugin.internal.semverMessage
import java.io.File
import kotlin.reflect.KClass
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.UntrackedTask
import org.gradle.api.tasks.options.Option
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.property
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin.ASSEMBLE_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.BUILD_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME

@UntrackedTask(because = "It must always print the version")
public abstract class PrintVersionTask
internal constructor(
    private val isRootProject: Boolean,
    private val projectName: String,
    private val schemeId: String,
    objects: ObjectFactory,
) : DefaultTask() {

    init {
        group = schemeId
        description =
            "Prints the $schemeId version. In the GitHub options, `<scheme>` is `$schemeId`."
    }

    @Input
    @Option(
        option = "githubOnlyRoot",
        description = "Set any GitHub option to work only on the root project print version task",
    )
    public val githubOnlyRoot: Property<Boolean> = objects.property<Boolean>().convention(false)

    @Input
    @Option(
        option = "githubEnvTag",
        description =
            "Set the version as `<scheme>-tag-subproject-name` environment variable of the GitHub Actions",
    )
    public val githubEnvTag: Property<Boolean> = objects.property<Boolean>().convention(false)

    @Input
    @Option(
        option = "githubEnvVersion",
        description =
            "Set the version as `<scheme>-version-subproject-name` environment variable of the GitHub Actions",
    )
    public val githubEnvVersion: Property<Boolean> = objects.property<Boolean>().convention(false)

    @Input
    @Option(
        option = "githubEnv",
        description =
            "Set the version as `<scheme>-subproject-name` environment variable of the GitHub Actions",
    )
    public val githubEnv: Property<Boolean> = objects.property<Boolean>().convention(false)

    @Input
    @Option(
        option = "githubOutputTag",
        description =
            "Set the version as `<scheme>-tag-subproject-name` output of the GitHub Actions",
    )
    public val githubOutputTag: Property<Boolean> = objects.property<Boolean>().convention(false)

    @Input
    @Option(
        option = "githubOutputVersion",
        description =
            "Set the version as `<scheme>-version-subproject-name` output of the GitHub Actions",
    )
    public val githubOutputVersion: Property<Boolean> =
        objects.property<Boolean>().convention(false)

    @Input
    @Option(
        option = "githubOutput",
        description =
            "Set the version as `<scheme>-subproject-name` output of the GitHub Actions `<scheme>` step ID",
    )
    public val githubOutput: Property<Boolean> = objects.property<Boolean>().convention(false)

    @get:Input public abstract val shouldLogMessage: Property<Boolean>

    @get:Input public abstract val tagPrefix: Property<String>

    @get:Input public abstract val version: Property<String>

    @TaskAction
    public fun run() {
        val shouldLogMessage: Boolean = shouldLogMessage.get()
        val version: String = version.get()
        val prefix: String = tagPrefix.get()
        val versionWithPrefix = "$prefix$version"

        val name: String =
            if (projectName.isBlank() || projectName == ":") "the root project" else projectName

        if (shouldLogMessage) semverMessage("$schemeId for $name: $versionWithPrefix")

        val onlyRoot: Boolean = githubOnlyRoot.orNull ?: false
        val allProjects: Boolean = !onlyRoot
        when {
            onlyRoot && isRootProject -> configureGitHub(prefix, version, versionWithPrefix)
            allProjects -> configureGitHub(prefix, version, versionWithPrefix)
        }
    }

    private fun configureGitHub(tagPrefix: String, version: String, versionWithPrefix: String) {
        val tagName = if (isRootProject) "$schemeId-tag" else "$schemeId-tag-$projectName"
        if (githubOutputTag.orNull == true) executeGitHubOutput(tagName, tagPrefix)
        if (githubEnvTag.orNull == true) executeGitHubEnvironmentVariable(tagName, tagPrefix)

        val versionName =
            if (isRootProject) "$schemeId-version" else "$schemeId-version-$projectName"
        if (githubOutputVersion.orNull == true) executeGitHubOutput(versionName, version)
        if (githubEnvVersion.orNull == true) executeGitHubEnvironmentVariable(versionName, version)

        val name = if (isRootProject) schemeId else "$schemeId-$projectName"
        if (githubOutput.orNull == true) executeGitHubOutput(name, versionWithPrefix)
        if (githubEnv.orNull == true) executeGitHubEnvironmentVariable(name, versionWithPrefix)
    }

    private fun executeGitHubOutput(key: String, value: String) {
        val snakeCaseKey = key.toSnakeCase()
        semverMessage("\nSetting `$snakeCaseKey` to `$value` as step output...")
        File(System.getenv("GITHUB_OUTPUT")).appendText("\n$snakeCaseKey=$value")
    }

    private fun executeGitHubEnvironmentVariable(key: String, value: String) {
        val snakeCaseKey = key.toSnakeCase()
        semverMessage("\nSetting `$snakeCaseKey` to `$value` as environment variable...")
        File(System.getenv("GITHUB_ENV")).appendText("\n$snakeCaseKey=$value")
    }

    private fun String.toSnakeCase(): String = map { char ->
        if (char.isUpperCase()) "_$char" else char.uppercaseChar()
    }
        .joinToString("")
        .replace(".", "_")
        .replace("-", "_")
}

internal fun Project.registerPrintVersionTask(
    scheme: VersionScheme,
    type: KClass<out PrintVersionTask>,
): TaskProvider<out PrintVersionTask> {
    val isRootProject: Boolean = isRootProject
    val prepareKotlinIdeaImportTask: Task = tasks.maybeCreate("prepareKotlinIdeaImport")

    val printVersionTask: TaskProvider<out PrintVersionTask> =
        tasks.register(scheme.printTaskName, type.java, isRootProject, name)

    prepareKotlinIdeaImportTask.dependsOn(printVersionTask)

    printVersionTask.configure { task ->
        task.dependsOn(scheme.writeTaskName)

        val shouldLogMessage: Provider<Boolean> =
            logOnlyOnRootProject(scheme).map { logOnlyOnRoot ->
                (logOnlyOnRoot && isRootProject) || !logOnlyOnRoot
            }
        task.shouldLogMessage.set(shouldLogMessage)

        task.tagPrefix.set(projectTagPrefix(scheme))
        task.version.set(version.toString())
    }

    tasks.named(ASSEMBLE_TASK_NAME).configure { task -> task.dependsOn(printVersionTask) }
    tasks.named(BUILD_TASK_NAME).configure { task -> task.dependsOn(printVersionTask) }
    tasks.named(CHECK_TASK_NAME).configure { task -> task.dependsOn(printVersionTask) }
    tasks.withType<Jar>().configureEach { task -> task.dependsOn(printVersionTask) }
    tasks.withType<Test>().configureEach { task -> task.dependsOn(printVersionTask) }

    return printVersionTask
}
