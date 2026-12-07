package com.javiersc.semver.project.gradle.plugin.internal

import com.javiersc.semver.project.gradle.plugin.versionExtension
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal fun Project.projectTagPrefix(scheme: VersionScheme): Provider<String> = provider {
    projectTagPrefixProperty(scheme).orNull ?: versionExtension(scheme).tagPrefix.get()
}
