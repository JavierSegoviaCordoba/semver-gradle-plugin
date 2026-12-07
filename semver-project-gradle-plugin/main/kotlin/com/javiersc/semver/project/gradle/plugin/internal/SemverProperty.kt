package com.javiersc.semver.project.gradle.plugin.internal

import java.util.Properties
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal const val DefaultTagPrefix = ""

internal fun Project.projectTagPrefixProperty(scheme: VersionScheme): Provider<String> =
    getSemverProperty(
        when (scheme) {
            VersionScheme.Semver -> SemverProperty.ProjectTagPrefix
        }
    )

internal fun Project.tagPrefixProperty(scheme: VersionScheme): Provider<String> =
    providers.provider {
        getSemverProperty(
                when (scheme) {
                    VersionScheme.Semver -> SemverProperty.TagPrefix
                }
            )
            .orNull ?: DefaultTagPrefix
    }

internal fun Project.stageProperty(scheme: VersionScheme): Provider<String> =
    getSemverProperty(
        when (scheme) {
            VersionScheme.Semver -> SemverProperty.Stage
        }
    )

internal val Project.scopeProperty: Provider<String>
    get() = getSemverProperty(SemverProperty.Scope)

internal fun Project.remoteProperty(scheme: VersionScheme): Provider<String> =
    getSemverProperty(
        when (scheme) {
            VersionScheme.Semver -> SemverProperty.Remote
        }
    )

internal fun Project.checkCleanProperty(scheme: VersionScheme): Provider<Boolean> =
    providers.provider {
        getSemverProperty(
                when (scheme) {
                    VersionScheme.Semver -> SemverProperty.CheckClean
                }
            )
            .orNull
            ?.toBoolean() ?: true
    }

internal fun Project.commitsMaxCount(scheme: VersionScheme): Provider<Int> =
    getSemverProperty(
            when (scheme) {
                VersionScheme.Semver -> SemverProperty.CommitsMaxCount
            }
        )
        .map(String::toInt)

internal fun Project.logOnlyOnRootProject(scheme: VersionScheme): Provider<Boolean> =
    providers.provider {
        getSemverProperty(
                when (scheme) {
                    VersionScheme.Semver -> SemverProperty.LogOnlyOnRootProject
                }
            )
            .orNull
            ?.toBoolean() ?: false
    }

internal enum class SemverProperty(val key: String) {
    ProjectTagPrefix("semver.project.tagPrefix"),
    TagPrefix("semver.tagPrefix"),
    Stage("semver.stage"),
    Scope("semver.scope"),
    Remote("semver.remote"),
    CheckClean("semver.checkClean"),
    CommitsMaxCount("semver.commitsMaxCount"),
    LogOnlyOnRootProject("semver.logOnlyOnRootProject"),
}

internal enum class Stage(private val value: String) {
    Auto("auto"),
    Final("final");

    operator fun invoke(): String = value
}

internal enum class Scope(private val value: String) {
    Auto("auto"),
    Major("major"),
    Minor("minor"),
    Patch("patch");

    override fun toString(): String = value
}

private fun Project.getSemverProperty(semverProperty: SemverProperty): Provider<String> =
    when {
        gradle.startParameter.projectProperties[semverProperty.key] != null -> {
            provider { gradle.startParameter.projectProperties[semverProperty.key] }
        }
        projectDir.resolve("gradle.properties").exists() -> {
            provider {
                Properties()
                    .apply {
                        projectDir.resolve("gradle.properties").inputStream().use { load(it) }
                    }
                    .getProperty(semverProperty.key)
            }
        }
        else -> {
            providers.gradleProperty(semverProperty.key)
        }
    }
