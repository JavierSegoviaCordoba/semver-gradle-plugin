package com.javiersc.semver.declarative.gradle.plugin

import com.javiersc.semver.declarative.dsl.Calver
import com.javiersc.semver.declarative.gradle.plugin.internal.configureVersioning
import com.javiersc.semver.gradle.plugin.CalverPlugin
import com.javiersc.semver.project.gradle.plugin.CalverExtension
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class CalverProjectReaction : Reaction<Calver, Project> {

    override fun on(data: Calver, project: Project, scope: ReactionScope) {
        project.configureVersioning(
            options = data,
            plugin = CalverPlugin::class,
            extension = CalverExtension::class,
        )
    }
}
