package com.javiersc.semver.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.CalverProjectPlugin
import com.javiersc.semver.settings.gradle.plugin.CalverSettingsPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.PluginAware
import org.gradle.kotlin.dsl.apply

public class CalverPlugin : Plugin<PluginAware> {
    override fun apply(target: PluginAware) {
        when (target) {
            is Project -> target.pluginManager.apply(CalverProjectPlugin::class)
            is Settings -> target.pluginManager.apply(CalverSettingsPlugin::class)
            else -> error("Calver cannot be applied to ${target::class}")
        }
    }
}
