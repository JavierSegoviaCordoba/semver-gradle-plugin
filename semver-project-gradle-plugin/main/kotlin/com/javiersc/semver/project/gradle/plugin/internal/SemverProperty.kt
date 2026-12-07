package com.javiersc.semver.project.gradle.plugin.internal

import java.util.Properties
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal const val DefaultTagPrefix = ""

internal fun Project.projectTagPrefixProperty(scheme: VersionScheme): Provider<String> =
    getVersionProperty(
        when (scheme) {
            VersionScheme.Semver -> SemverProperty.ProjectTagPrefix
            VersionScheme.Calver -> CalverProperty.ProjectTagPrefix
        }
    )

internal fun Project.tagPrefixProperty(scheme: VersionScheme): Provider<String> =
    providers.provider {
        getVersionProperty(
                when (scheme) {
                    VersionScheme.Semver -> SemverProperty.TagPrefix
                    VersionScheme.Calver -> CalverProperty.TagPrefix
                }
            )
            .orNull ?: DefaultTagPrefix
    }

internal fun Project.stageProperty(scheme: VersionScheme): Provider<String> =
    getVersionProperty(
        when (scheme) {
            VersionScheme.Semver -> SemverProperty.Stage
            VersionScheme.Calver -> CalverProperty.Stage
        }
    )

internal val Project.scopeProperty: Provider<String>
    get() = getVersionProperty(SemverProperty.Scope)

internal fun Project.remoteProperty(scheme: VersionScheme): Provider<String> =
    getVersionProperty(
        when (scheme) {
            VersionScheme.Semver -> SemverProperty.Remote
            VersionScheme.Calver -> CalverProperty.Remote
        }
    )

internal fun Project.checkCleanProperty(scheme: VersionScheme): Provider<Boolean> =
    providers.provider {
        getVersionProperty(
                when (scheme) {
                    VersionScheme.Semver -> SemverProperty.CheckClean
                    VersionScheme.Calver -> CalverProperty.CheckClean
                }
            )
            .orNull
            ?.toBoolean() ?: true
    }

internal fun Project.commitsMaxCount(scheme: VersionScheme): Provider<Int> =
    getVersionProperty(
            when (scheme) {
                VersionScheme.Semver -> SemverProperty.CommitsMaxCount
                VersionScheme.Calver -> CalverProperty.CommitsMaxCount
            }
        )
        .map(String::toInt)

internal fun Project.logOnlyOnRootProject(scheme: VersionScheme): Provider<Boolean> =
    providers.provider {
        getVersionProperty(
                when (scheme) {
                    VersionScheme.Semver -> SemverProperty.LogOnlyOnRootProject
                    VersionScheme.Calver -> CalverProperty.LogOnlyOnRootProject
                }
            )
            .orNull
            ?.toBoolean() ?: false
    }

internal sealed interface VersionProperty {
    val key: String
}

internal enum class SemverProperty(override val key: String) : VersionProperty {
    ProjectTagPrefix("semver.project.tagPrefix"),
    TagPrefix("semver.tagPrefix"),
    Stage("semver.stage"),
    Scope("semver.scope"),
    Remote("semver.remote"),
    CheckClean("semver.checkClean"),
    CommitsMaxCount("semver.commitsMaxCount"),
    LogOnlyOnRootProject("semver.logOnlyOnRootProject"),
}

internal enum class CalverProperty(override val key: String) : VersionProperty {
    ProjectTagPrefix("calver.project.tagPrefix"),
    TagPrefix("calver.tagPrefix"),
    Stage("calver.stage"),
    Remote("calver.remote"),
    CheckClean("calver.checkClean"),
    CommitsMaxCount("calver.commitsMaxCount"),
    LogOnlyOnRootProject("calver.logOnlyOnRootProject"),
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

private fun Project.getVersionProperty(property: VersionProperty): Provider<String> =
    when {
        gradle.startParameter.projectProperties[property.key] != null -> {
            provider { gradle.startParameter.projectProperties[property.key] }
        }
        projectDir.resolve("gradle.properties").exists() -> {
            provider {
                Properties()
                    .apply {
                        projectDir.resolve("gradle.properties").inputStream().use { load(it) }
                    }
                    .getProperty(property.key)
            }
        }
        else -> {
            providers.gradleProperty(property.key)
        }
    }
