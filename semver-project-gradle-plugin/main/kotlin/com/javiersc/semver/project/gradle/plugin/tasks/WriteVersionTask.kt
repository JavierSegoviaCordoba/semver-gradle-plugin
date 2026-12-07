package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.projectTagPrefix
import kotlin.reflect.KClass
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin.ASSEMBLE_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.BUILD_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME

@CacheableTask
public abstract class WriteVersionTask
internal constructor(schemeId: String, objects: ObjectFactory, layout: ProjectLayout) :
    DefaultTask() {

    init {
        group = schemeId
    }

    @get:Input public abstract val tagPrefix: Property<String>

    @get:Input public abstract val version: Property<String>

    @OutputFile
    public val versionFile: RegularFileProperty =
        objects.fileProperty().convention(layout.buildDirectory.file("$schemeId/version.txt"))

    @TaskAction
    public fun run() {
        val version: String = version.get()
        val prefix: String = tagPrefix.get()
        val versionWithPrefix = "$prefix$version"

        versionFile.get().asFile.apply {
            parentFile.mkdirs()
            createNewFile()
            writeText(
                """
                    |$version
                    |$versionWithPrefix
                    |
                """
                    .trimMargin()
            )
        }
    }
}

internal fun Project.registerWriteVersionTask(
    scheme: VersionScheme,
    type: KClass<out WriteVersionTask>,
): TaskProvider<out WriteVersionTask> {
    val writeVersionTask: TaskProvider<out WriteVersionTask> =
        tasks.register(scheme.writeTaskName, type.java)

    writeVersionTask.configure { task ->
        task.tagPrefix.set(projectTagPrefix(scheme))
        task.version.set(version.toString())
    }

    tasks.named(ASSEMBLE_TASK_NAME).configure { task -> task.dependsOn(writeVersionTask) }
    tasks.named(BUILD_TASK_NAME).configure { task -> task.dependsOn(writeVersionTask) }
    tasks.named(CHECK_TASK_NAME).configure { task -> task.dependsOn(writeVersionTask) }
    tasks.withType<Jar>().configureEach { task -> task.dependsOn(writeVersionTask) }
    tasks.withType<Test>().configureEach { task -> task.dependsOn(writeVersionTask) }

    return writeVersionTask
}
