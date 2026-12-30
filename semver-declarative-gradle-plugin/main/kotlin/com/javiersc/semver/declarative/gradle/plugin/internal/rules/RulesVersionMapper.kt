package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.project.gradle.plugin.VersionMapper

internal data class RulesVersionMapper(private val rules: List<VersionRule>) : VersionMapper {

    override fun map(version: GradleVersion): String {
        val rule: VersionRule? = rules.firstOrNull { rule: VersionRule -> rule.matches(version) }
        return (rule?.change?.applyTo(version) ?: version).toString()
    }
}
