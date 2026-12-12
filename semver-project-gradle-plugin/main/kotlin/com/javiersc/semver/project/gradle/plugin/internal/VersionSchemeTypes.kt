package com.javiersc.semver.project.gradle.plugin.internal

import com.javiersc.semver.project.gradle.plugin.CalverProjectPlugin
import com.javiersc.semver.project.gradle.plugin.SemverProjectPlugin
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
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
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
    checkOnlyOneVersionScheme(scheme)
    pluginManager.apply(BasePlugin::class)

    registerVersionExtension(scheme, types.extension)

    if (versionExtension(scheme).isEnabled.get()) {
        val gitTagBuildService: Provider<GitBuildService> = GitBuildService.register(this, scheme)
        if (scheme == VersionScheme.Semver) checkScopeCorrectness()
        configureVersion(scheme)
        registerPrintVersionTask(scheme, types.printTask)
        registerWriteVersionTask(scheme, types.writeTask)
        registerCreateVersionTagTask(scheme, types.createTagTask, gitTagBuildService)
        registerPushVersionTagTask(scheme, types.pushTagTask, gitTagBuildService)
    }
}

/**
 * Semver and Calver both set `project.version`, so with both applied the last one would win without
 * notice. It fails whatever the order they are applied in.
 */
private fun Project.checkOnlyOneVersionScheme(scheme: VersionScheme) {
    val other: VersionScheme =
        when (scheme) {
            VersionScheme.Semver -> VersionScheme.Calver
            VersionScheme.Calver -> VersionScheme.Semver
        }
    val otherPlugin: Class<out Plugin<Project>> =
        when (other) {
            VersionScheme.Semver -> SemverProjectPlugin::class.java
            VersionScheme.Calver -> CalverProjectPlugin::class.java
        }
    plugins.withType(otherPlugin).configureEach {
        throw GradleException(
            "${scheme.title} and ${other.title} cannot be applied to the same project " +
                "('$path'), apply only one of them"
        )
    }
}

private fun Project.configureVersion(scheme: VersionScheme) {
    val gradleVersionProvider: Provider<String> = VersionValueSource.register(this, scheme)
    version = VersionProperty(gradleVersionProvider)

    // It is possible third party plugin breaks lazy configuration by calling `project.version`
    // too early, applying the calculated version in `afterEvaluate` fix it sometimes.
    afterEvaluate { proj ->
        val gradleVersionProviderProj: Provider<String> = VersionValueSource.register(proj, scheme)
        proj.version = VersionProperty(gradleVersionProviderProj)
    }
}
