@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")

package com.javiersc.semver.settings.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

public class CalverSettingsPlugin : Plugin<Settings> {

    override fun apply(target: Settings) {
        target.configureVersionScheme(
            scheme = VersionScheme.Calver,
            type = CalverSettingsExtension::class,
            pluginId = "com.javiersc.calver",
        )
    }
}
