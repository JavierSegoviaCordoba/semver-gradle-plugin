package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.semver.declarative.dsl.Conditions
import com.javiersc.semver.declarative.dsl.NamedValue
import com.javiersc.semver.declarative.dsl.TextMatch
import com.javiersc.semver.declarative.dsl.VersionPart
import com.javiersc.semver.declarative.dsl.VersionText
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory

internal fun Provider<Conditions>.toVersionConditions(
    providers: ProviderFactory
): List<VersionCondition> = orNull?.toVersionConditions(providers).orEmpty()

private fun Conditions.toVersionConditions(providers: ProviderFactory): List<VersionCondition> =
    versionConditions() +
        gradleProperties().toExternalValues(providers::gradleProperty) +
        environmentVariables().toExternalValues(providers::environmentVariable)

private fun Conditions.versionConditions(): List<VersionCondition> =
    listOfNotNull(
        version().orNull?.let { text: VersionText -> VersionCondition.Version(text.toMatcher()) },
        major().toPartEqualTo(VersionPart.major),
        minor().toPartEqualTo(VersionPart.minor),
        patch().toPartEqualTo(VersionPart.patch),
        stageName().orNull?.let(VersionCondition::StageName),
        stageNumber().orNull?.let(VersionCondition::StageNumber),
    ) + has().getOrElse(emptyList()).map(VersionCondition::HasPart)

private fun Provider<Int>.toPartEqualTo(part: VersionPart): VersionCondition? =
    orNull?.let { expected: Int ->
        VersionCondition.PartEqualTo(part, "$expected")
    }

private fun Provider<List<NamedValue>>.toExternalValues(
    valueOf: (String) -> Provider<String>
): List<VersionCondition> =
    getOrElse(emptyList()).map { namedValue: NamedValue ->
        VersionCondition.ExternalValue(
            value = valueOf(namedValue.name().get()).orNull,
            matcher = namedValue.toMatcher(),
        )
    }

private fun TextMatch.toMatcher(): TextMatcher =
    TextMatcher(
        equalTo = equalTo().orNull,
        contains = contains().orNull,
        startsWith = startsWith().orNull,
        endsWith = endsWith().orNull,
        regex = matches().orNull?.toRegex(),
    )
