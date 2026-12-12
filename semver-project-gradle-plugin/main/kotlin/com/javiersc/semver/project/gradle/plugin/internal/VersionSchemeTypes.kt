package com.javiersc.semver.project.gradle.plugin.internal

import com.javiersc.semver.project.gradle.plugin.VersionExtension
import com.javiersc.semver.project.gradle.plugin.VersionProperty
import com.javiersc.semver.project.gradle.plugin.registerVersionExtension
import com.javiersc.semver.project.gradle.plugin.services.GitBuildService
import com.javiersc.semver.project.gradle.plugin.tasks.CreateVersionTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.PrintVersionTask
import com.javiersc.semver.project.gradle.plugin.tasks.PushVersionTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.WriteVersionTask
import com.javiersc.semver.project.gradle.plugin.tasks.registerCreateVersionTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.registerPrintVersionTask
import com.javiersc.semver.project.gradle.plugin.tasks.registerPushVersionTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.registerWriteVersionTask
import com.javiersc.semver.project.gradle.plugin.valuesources.VersionValueSource
import com.javiersc.semver.project.gradle.plugin.versionExtension
import kotlin.reflect.KClass
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.apply

internal class VersionSchemeTypes(
    val extension: KClass<out VersionExtension>,
    val printTask: KClass<out PrintVersionTask>,
    val writeTask: KClass<out WriteVersionTask>,
    val createTagTask: KClass<out CreateVersionTagTask>,
    val pushTagTask: KClass<out PushVersionTagTask>,
)

internal fun Project.configureVersionScheme(scheme: VersionScheme, types: VersionSchemeTypes) {
    pluginManager.apply(BasePlugin::class)

    registerVersionExtension(scheme, types.extension)
    val isEnabled: Property<Boolean> = versionExtension(scheme).isEnabled

    // `false` from the settings plugin is already known here, so nothing is configured
    if (!isEnabled.get()) return

    val gitTagBuildService: Provider<GitBuildService> = GitBuildService.register(this, scheme)
    checkScopeCorrectness()
    configureVersion(scheme)
    registerPrintVersionTask(scheme, types.printTask)
    registerWriteVersionTask(scheme, types.writeTask)
    registerCreateVersionTagTask(scheme, types.createTagTask, gitTagBuildService)
    registerPushVersionTagTask(scheme, types.pushTagTask, gitTagBuildService)

    // `false` from the build script is only known after it is evaluated
    afterEvaluate { proj -> if (!isEnabled.get()) proj.disableVersionTasks(scheme) }
}

private fun Project.configureVersion(scheme: VersionScheme) {
    version = VersionProperty(versionIfEnabled(scheme))

    // It is possible third party plugin breaks lazy configuration by calling `project.version`
    // too early, applying the calculated version in `afterEvaluate` fix it sometimes.
    afterEvaluate { proj ->
        if (proj.versionExtension(scheme).isEnabled.get()) {
            proj.version = VersionProperty(proj.versionIfEnabled(scheme))
        }
    }
}

/** The calculated version, or Gradle's default version if the scheme is disabled. */
private fun Project.versionIfEnabled(scheme: VersionScheme): Provider<String> {
    val calculatedVersion: Provider<String> = VersionValueSource.register(this, scheme)
    val defaultVersion: Provider<String> = provider { Project.DEFAULT_VERSION }
    return versionExtension(scheme).isEnabled.flatMap { isEnabled: Boolean ->
        if (isEnabled) calculatedVersion else defaultVersion
    }
}

private fun Project.disableVersionTasks(scheme: VersionScheme) {
    val taskNames: List<String> =
        listOf(
            scheme.printTaskName,
            scheme.writeTaskName,
            scheme.createTagTaskName,
            scheme.pushTagTaskName,
        )
    for (taskName in taskNames) {
        tasks.named(taskName).configure { task -> task.enabled = false }
    }
}
