package com.javiersc.semver.declarative.gradle.plugin.internal

import com.javiersc.semver.declarative.dsl.VersioningOptions
import com.javiersc.semver.declarative.gradle.plugin.internal.rules.toVersionMapper
import com.javiersc.semver.settings.gradle.plugin.VersionSettingsExtension
import kotlin.reflect.KClass
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.PluginAware
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

internal fun Settings.configureVersioning(
    options: VersioningOptions,
    plugin: KClass<out Plugin<PluginAware>>,
    extension: KClass<out VersionSettingsExtension>,
) {
    if (options.enabled().get()) {
        pluginManager.apply(plugin)
        extensions.configure(extension) { versionExtension: VersionSettingsExtension ->
            versionExtension.gitDir.fileProvider(
                providers.provider { rootDir.resolve(options.gitDirOrDefault) }
            )
            versionExtension.commitsMaxCount.set(options.commitsMaxCountOrDefault)
            versionExtension.tagPrefix.set(options.tagPrefix())
            versionExtension.mapVersion(options.toVersionMapper(providers))
        }
    }
}
