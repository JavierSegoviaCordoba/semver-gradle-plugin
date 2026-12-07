package com.javiersc.semver.project.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.internal.VersionSchemeTypes
import com.javiersc.semver.project.gradle.plugin.internal.configureVersionScheme
import com.javiersc.semver.project.gradle.plugin.tasks.CreateSemverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.PrintSemverTask
import com.javiersc.semver.project.gradle.plugin.tasks.PushSemverTagTask
import com.javiersc.semver.project.gradle.plugin.tasks.WriteSemverTask
import org.gradle.api.Plugin
import org.gradle.api.Project

public class SemverProjectPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.configureVersionScheme(
            scheme = VersionScheme.Semver,
            types =
                VersionSchemeTypes(
                    extension = SemverExtension::class,
                    printTask = PrintSemverTask::class,
                    writeTask = WriteSemverTask::class,
                    createTagTask = CreateSemverTagTask::class,
                    pushTagTask = PushSemverTagTask::class,
                ),
        )
    }
}
