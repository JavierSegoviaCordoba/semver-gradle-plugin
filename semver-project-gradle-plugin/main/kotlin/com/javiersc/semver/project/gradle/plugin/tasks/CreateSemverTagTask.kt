package com.javiersc.semver.project.gradle.plugin.tasks

import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault
public abstract class CreateSemverTagTask : CreateVersionTagTask(VersionScheme.Semver.id) {

    public companion object {

        public const val NAME: String = "createSemverTag"
    }
}
