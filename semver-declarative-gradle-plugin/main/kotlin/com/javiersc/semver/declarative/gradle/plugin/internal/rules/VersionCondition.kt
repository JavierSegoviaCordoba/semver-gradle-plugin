package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.declarative.dsl.VersionPart
import java.io.Serializable

internal sealed interface VersionCondition : Serializable {

    fun matches(version: GradleVersion): Boolean

    data class Version(private val matcher: TextMatcher) : VersionCondition {
        override fun matches(version: GradleVersion): Boolean = matcher.matches("$version")
    }

    data class PartEqualTo(private val part: VersionPart, private val expected: String) :
        VersionCondition {
        override fun matches(version: GradleVersion): Boolean = version.valueOf(part) == expected
    }

    data class StageName(private val expected: String) : VersionCondition {
        override fun matches(version: GradleVersion): Boolean = version.stage?.name == expected
    }

    data class StageNumber(private val expected: Int) : VersionCondition {
        override fun matches(version: GradleVersion): Boolean = version.stage?.num == expected
    }

    data class HasPart(private val part: VersionPart) : VersionCondition {
        override fun matches(version: GradleVersion): Boolean = version.valueOf(part) != null
    }

    data class ExternalValue(private val value: String?, private val matcher: TextMatcher) :
        VersionCondition {
        override fun matches(version: GradleVersion): Boolean =
            value != null && matcher.matches(value)
    }
}

private fun GradleVersion.valueOf(part: VersionPart): String? =
    when (part) {
        VersionPart.major -> "$major"
        VersionPart.minor -> "$minor"
        VersionPart.patch -> "$patch"
        VersionPart.stage -> stage?.toString()
        VersionPart.commits -> commits?.toString()
        VersionPart.hash -> hash
        VersionPart.metadata -> metadata
    }
