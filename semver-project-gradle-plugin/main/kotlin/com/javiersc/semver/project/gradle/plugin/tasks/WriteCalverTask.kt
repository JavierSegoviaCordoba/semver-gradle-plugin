package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import javax.inject.Inject
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.OutputFile

@CacheableTask
public abstract class WriteCalverTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) :
    WriteVersionTask(VersionScheme.Calver.id) {

    @OutputFile
    public val calverFile: RegularFileProperty =
        objects.fileProperty().convention(layout.buildDirectory.file("calver/version.txt"))

    override val outputFile: RegularFileProperty
        get() = calverFile

    public companion object {

        public const val NAME: String = "writeCalver"
    }
}
