package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.dsl.SemverSettings
import com.javiersc.semver.declarative.gradle.plugin.internal.configureVersioning
import com.javiersc.semver.gradle.plugin.SemverPlugin
import com.javiersc.semver.settings.gradle.plugin.SemverSettingsExtension
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class SemverSettingsReaction : Reaction<SemverSettings, Settings> {

    override fun on(data: SemverSettings, settings: Settings, scope: ReactionScope) {
        settings.configureVersioning(
            options = data,
            plugin = SemverPlugin::class,
            extension = SemverSettingsExtension::class,
        )
    }
}
