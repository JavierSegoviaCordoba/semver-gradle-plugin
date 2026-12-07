package com.javiersc.semver.project.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.VersionSchemeTypes
import com.javiersc.semver.project.gradle.plugin.internal.configureVersionScheme
import com.javiersc.semver.project.gradle.plugin.tasks.CreateCalverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.PrintCalverTask
import com.javiersc.semver.project.gradle.plugin.tasks.PushCalverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.WriteCalverTask
import org.gradle.api.Plugin
import org.gradle.api.Project

public class CalverProjectPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.configureVersionScheme(
            scheme = VersionScheme.Calver,
            types =
                VersionSchemeTypes(
                    extension = CalverExtension::class,
                    printTask = PrintCalverTask::class,
                    writeTask = WriteCalverTask::class,
                    createTagTask = CreateCalverTagTask::class,
                    pushTagTask = PushCalverTagTask::class,
                ),
        )
    }
}
