@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")

package com.javiersc.semver.settings.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

public class SemverSettingsPlugin : Plugin<Settings> {

    override fun apply(target: Settings) {
        target.configureVersionScheme(
            scheme = VersionScheme.Semver,
            type = SemverSettingsExtension::class,
            pluginId = "com.javiersc.semver",
        )
    }
}
