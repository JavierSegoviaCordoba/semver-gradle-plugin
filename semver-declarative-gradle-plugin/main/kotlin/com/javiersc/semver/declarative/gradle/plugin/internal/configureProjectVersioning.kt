package com.javiersc.semver.declarative.gradle.plugin.internal

import com.javiersc.semver.declarative.dsl.VersioningOptions
import com.javiersc.semver.declarative.gradle.plugin.internal.rules.toVersionMapper
import com.javiersc.semver.project.gradle.plugin.VersionExtension
import kotlin.reflect.KClass
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.PluginAware
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

internal fun Project.configureVersioning(
    options: VersioningOptions,
    plugin: KClass<out Plugin<PluginAware>>,
    extension: KClass<out VersionExtension>,
) {
    if (options.enabled().get()) {
        pluginManager.apply(plugin)
        extensions.configure(extension) { versionExtension: VersionExtension ->
            versionExtension.gitDir.fileProvider(
                provider { rootDir.resolve(options.gitDirOrDefault) }
            )
            versionExtension.commitsMaxCount.set(options.commitsMaxCountOrDefault)
            versionExtension.tagPrefix.set(options.tagPrefix())
            versionExtension.mapVersion(options.toVersionMapper(providers))
        }
    } else {
        checkIsNotEnabledInSettings(plugin)
    }
}

private fun Project.checkIsNotEnabledInSettings(plugin: KClass<out Plugin<PluginAware>>) {
    if (plugins.hasPlugin(plugin.java)) {
        throw GradleException(
            "The versioning of '$path' cannot be disabled because it is enabled in the settings, " +
                "enable it only in the projects that need it"
        )
    }
}
