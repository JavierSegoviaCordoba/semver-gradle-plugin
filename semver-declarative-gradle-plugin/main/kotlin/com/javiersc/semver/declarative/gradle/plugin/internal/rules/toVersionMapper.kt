package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.semver.declarative.dsl.MapVersion
import com.javiersc.semver.declarative.dsl.VersioningOptions
import com.javiersc.semver.project.gradle.plugin.VersionMapper
import org.gradle.api.provider.ProviderFactory

internal fun VersioningOptions.toVersionMapper(providers: ProviderFactory): VersionMapper =
    RulesVersionMapper(
        rules =
            mapVersions().getOrElse(emptyList()).map { mapVersion: MapVersion ->
                mapVersion.toVersionRule(providers)
            }
    )

private fun MapVersion.toVersionRule(providers: ProviderFactory): VersionRule =
    VersionRule(
        all = all().toVersionConditions(providers),
        any = any().toVersionConditions(providers),
        none = none().toVersionConditions(providers),
        change = version().toVersionChange(providers),
    )
