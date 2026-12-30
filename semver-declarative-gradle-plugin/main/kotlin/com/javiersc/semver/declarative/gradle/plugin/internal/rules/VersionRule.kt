package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.gradle.version.GradleVersion
import java.io.Serializable

internal data class VersionRule(
    val all: List<VersionCondition> = emptyList(),
    val any: List<VersionCondition> = emptyList(),
    val none: List<VersionCondition> = emptyList(),
    val change: VersionChange,
) : Serializable {

    fun matches(version: GradleVersion): Boolean =
        all.all { condition: VersionCondition -> condition.matches(version) } &&
            (any.isEmpty() ||
                any.any { condition: VersionCondition -> condition.matches(version) }) &&
            none.none { condition: VersionCondition -> condition.matches(version) }
}
