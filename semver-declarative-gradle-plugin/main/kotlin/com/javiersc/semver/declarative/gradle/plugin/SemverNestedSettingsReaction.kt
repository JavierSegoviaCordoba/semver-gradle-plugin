package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.dsl.Semver
import com.javiersc.semver.declarative.gradle.plugin.internal.configureVersioning
import com.javiersc.semver.gradle.plugin.SemverPlugin
import com.javiersc.semver.settings.gradle.plugin.SemverSettingsExtension
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class SemverNestedSettingsReaction : Reaction<Semver, Settings> {

    override fun on(data: Semver, settings: Settings, scope: ReactionScope) {
        settings.configureVersioning(
            options = data,
            plugin = SemverPlugin::class,
            extension = SemverSettingsExtension::class,
        )
    }
}
