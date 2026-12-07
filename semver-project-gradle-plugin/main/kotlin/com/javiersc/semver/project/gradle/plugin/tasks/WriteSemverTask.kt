package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import javax.inject.Inject
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.CacheableTask

@CacheableTask
public abstract class WriteSemverTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) :
    WriteVersionTask(VersionScheme.Semver.id, objects, layout) {

    public companion object {

        public const val NAME: String = "writeSemver"
    }
}
