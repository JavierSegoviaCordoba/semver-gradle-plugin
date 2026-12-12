package com.javiersc.semver.project.gradle.plugin.internal

import java.util.Properties
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal const val DefaultTagPrefix = ""

internal fun Project.projectTagPrefixProperty(scheme: VersionScheme): Provider<String> =
    getSchemeProperty(scheme, SchemeProperty.ProjectTagPrefix)

internal fun Project.tagPrefixProperty(scheme: VersionScheme): Provider<String> =
    providers.provider {
        getSchemeProperty(scheme, SchemeProperty.TagPrefix).orNull ?: DefaultTagPrefix
    }

internal fun Project.stageProperty(scheme: VersionScheme): Provider<String> =
    getSchemeProperty(scheme, SchemeProperty.Stage)

internal val Project.scopeProperty: Provider<String>
    get() = getSchemeProperty(VersionScheme.Semver, SchemeProperty.Scope)

internal fun Project.remoteProperty(scheme: VersionScheme): Provider<String> =
    getSchemeProperty(scheme, SchemeProperty.Remote)

internal fun Project.checkCleanProperty(scheme: VersionScheme): Provider<Boolean> =
    providers.provider {
        getSchemeProperty(scheme, SchemeProperty.CheckClean).orNull?.toBoolean() ?: true
    }

internal fun Project.commitsMaxCount(scheme: VersionScheme): Provider<Int> =
    getSchemeProperty(scheme, SchemeProperty.CommitsMaxCount).map(String::toInt)

internal fun Project.logOnlyOnRootProject(scheme: VersionScheme): Provider<Boolean> =
    providers.provider {
        getSchemeProperty(scheme, SchemeProperty.LogOnlyOnRootProject).orNull?.toBoolean() ?: false
    }

/** A Gradle property of a version scheme, read as `<scheme id>.<name>`, e.g. `semver.tagPrefix`. */
internal enum class SchemeProperty(private val propertyName: String) {
    ProjectTagPrefix("project.tagPrefix"),
    TagPrefix("tagPrefix"),
    Stage("stage"),
    Scope("scope"),
    Remote("remote"),
    CheckClean("checkClean"),
    CommitsMaxCount("commitsMaxCount"),
    LogOnlyOnRootProject("logOnlyOnRootProject");

    fun key(scheme: VersionScheme): String = "${scheme.id}.$propertyName"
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

private fun Project.getSchemeProperty(
    scheme: VersionScheme,
    property: SchemeProperty,
): Provider<String> {
    val key: String = property.key(scheme)
    return when {
        gradle.startParameter.projectProperties[key] != null -> {
            provider { gradle.startParameter.projectProperties[key] }
        }
        projectDir.resolve("gradle.properties").exists() -> {
            provider {
                Properties()
                    .apply {
                        projectDir.resolve("gradle.properties").inputStream().use { load(it) }
                    }
                    .getProperty(key)
            }
        }
        else -> {
            providers.gradleProperty(key)
        }
    }
}
