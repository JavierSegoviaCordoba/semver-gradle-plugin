package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault
public abstract class CreateCalverTagTask : CreateVersionTagTask(VersionScheme.Calver.id) {

    public companion object {

        public const val NAME: String = "createCalverTag"
    }
}
