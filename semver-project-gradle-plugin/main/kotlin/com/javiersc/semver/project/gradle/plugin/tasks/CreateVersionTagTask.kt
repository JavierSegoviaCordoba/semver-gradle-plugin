package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.projectTagPrefix
import com.javiersc.semver.project.gradle.plugin.internal.tagPrefixProperty
import com.javiersc.semver.project.gradle.plugin.services.GitBuildService
import kotlin.reflect.KClass
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault
public abstract class CreateVersionTagTask internal constructor(schemeId: String) : DefaultTask() {

    @get:Internal internal abstract val tagPrefixProperty: Property<String>

    @get:Internal internal abstract val projectTagPrefix: Property<String>

    @get:Internal internal abstract val version: Property<String>

    @get:Internal internal abstract val gitTagBuildService: Property<GitBuildService>

    init {
        group = schemeId
    }

    @TaskAction
    public fun run() {
        gitTagBuildService
            .get()
            .createTag(tagPrefixProperty.get(), projectTagPrefix.get(), version.get())
    }
}

internal fun Project.registerCreateVersionTagTask(
    scheme: VersionScheme,
    type: KClass<out CreateVersionTagTask>,
    gitTagBuildService: Provider<GitBuildService>,
) {
    tasks.register(scheme.createTagTaskName, type.java).configure { task ->
        task.tagPrefixProperty.set(tagPrefixProperty(scheme))
        task.projectTagPrefix.set(projectTagPrefix(scheme))
        task.version.set(version.toString())
        task.gitTagBuildService.set(gitTagBuildService)
        task.usesService(gitTagBuildService)
        task.dependsOn(scheme.printTaskName)
        task.dependsOn(scheme.writeTaskName)
    }
}
