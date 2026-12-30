package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.dsl.CalverSettings
import com.javiersc.semver.declarative.gradle.plugin.internal.configureVersioning
import com.javiersc.semver.gradle.plugin.CalverPlugin
import com.javiersc.semver.settings.gradle.plugin.CalverSettingsExtension
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class CalverSettingsReaction : Reaction<CalverSettings, Settings> {

    override fun on(data: CalverSettings, settings: Settings, scope: ReactionScope) {
        settings.configureVersioning(
            options = data,
            plugin = CalverPlugin::class,
            extension = CalverSettingsExtension::class,
        )
    }
}
