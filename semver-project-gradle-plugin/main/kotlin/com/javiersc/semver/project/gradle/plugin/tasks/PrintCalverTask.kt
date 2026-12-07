package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import javax.inject.Inject
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.UntrackedTask

@UntrackedTask(because = "It must always print the version")
public abstract class PrintCalverTask
@Inject
constructor(isRootProject: Boolean, projectName: String, objects: ObjectFactory) :
    PrintVersionTask(isRootProject, projectName, VersionScheme.Calver.id, objects) {

    public companion object {

        public const val NAME: String = "printCalver"
    }
}
