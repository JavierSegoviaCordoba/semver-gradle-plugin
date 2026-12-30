package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.dsl.Semver
import com.javiersc.semver.declarative.gradle.plugin.internal.configureVersioning
import com.javiersc.semver.gradle.plugin.SemverPlugin
import com.javiersc.semver.project.gradle.plugin.SemverExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class SemverProjectReaction : Reaction<Semver, Project> {

    override fun on(data: Semver, project: Project, scope: ReactionScope) {
        project.configureVersioning(
            options = data,
            plugin = SemverPlugin::class,
            extension = SemverExtension::class,
        )
    }
}
