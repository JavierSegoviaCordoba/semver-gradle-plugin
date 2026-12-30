package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.semver.declarative.dsl.GradleProperty
import com.javiersc.semver.declarative.dsl.MappedVersion
import com.javiersc.semver.declarative.dsl.Number
import com.javiersc.semver.declarative.dsl.Stage
import com.javiersc.semver.declarative.dsl.Text
import com.javiersc.semver.declarative.dsl.VersionPart
import org.gradle.api.provider.ProviderFactory

internal fun MappedVersion.toVersionChange(providers: ProviderFactory): VersionChange {
    val stage: Stage? = stage().orNull
    return VersionChange(
        keep = keep().getOrElse(VersionPart.entries).toSet(),
        major = major().orNull?.toVersionValue(providers),
        minor = minor().orNull?.toVersionValue(providers),
        patch = patch().orNull?.toVersionValue(providers),
        stageName = stage?.name()?.orNull?.toVersionValue(providers),
        stageNumber = stage?.number()?.orNull?.toVersionValue(providers),
        commits = commits().orNull?.toVersionValue(providers),
        hash = hash().orNull?.toVersionValue(providers),
        metadata =
            metadata().getOrElse(emptyList()).map { text: Text -> text.toVersionValue(providers) },
    )
}

private fun Text.toVersionValue(providers: ProviderFactory): VersionValue =
    when (this) {
        is Text.StringValue -> VersionValue.Literal(value)
        is GradleProperty -> toProperty(providers)
    }

private fun Number.toVersionValue(providers: ProviderFactory): VersionValue =
    when (this) {
        is Number.IntValue -> VersionValue.Literal("$value")
        is GradleProperty -> toProperty(providers)
    }

private fun GradleProperty.toProperty(providers: ProviderFactory): VersionValue {
    val propertyName: String = name().get()
    return VersionValue.Property(
        name = propertyName,
        value = providers.gradleProperty(propertyName).orNull,
    )
}
