package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.declarative.dsl.VersionPart
import java.io.Serializable
import org.gradle.api.GradleException

internal data class VersionChange(
    val keep: Set<VersionPart> = VersionPart.entries.toSet(),
    val major: VersionValue? = null,
    val minor: VersionValue? = null,
    val patch: VersionValue? = null,
    val stageName: VersionValue? = null,
    val stageNumber: VersionValue? = null,
    val commits: VersionValue? = null,
    val hash: VersionValue? = null,
    val metadata: List<VersionValue> = emptyList(),
) : Serializable {

    fun applyTo(version: GradleVersion): GradleVersion =
        GradleVersion(
            major = major.numberOr(VersionPart.major, version.major),
            minor = minor.numberOr(VersionPart.minor, version.minor),
            patch = patch.numberOr(VersionPart.patch, version.patch),
            stageName = stageName?.text ?: version.stage?.name.ifKept(VersionPart.stage),
            stageNum = stageNumber(version),
            commits = commits?.number ?: version.commits.ifKept(VersionPart.commits),
            hash = hash?.text ?: version.hash.ifKept(VersionPart.hash),
            metadata = joinedMetadata ?: version.metadata.ifKept(VersionPart.metadata),
        )

    private val joinedMetadata: String?
        get() =
            metadata
                .takeIf { values: List<VersionValue> -> values.isNotEmpty() }
                ?.joinToString("-") { value: VersionValue -> value.text }

    private fun stageNumber(version: GradleVersion): Int? {
        val name: String? = stageName?.text ?: version.stage?.name
        return if (name.equals(SNAPSHOT, ignoreCase = true)) null
        else stageNumber?.number ?: version.stage?.num.ifKept(VersionPart.stage)
    }

    private fun VersionValue?.numberOr(part: VersionPart, calculated: Int): Int =
        this?.number
            ?: calculated.ifKept(part)
            ?: throw GradleException(
                "'$part' is required in a version, add ':$part' to 'keep' or set its value"
            )

    private fun <T> T.ifKept(part: VersionPart): T? = takeIf { part in keep }

    private companion object {
        const val SNAPSHOT: String = "SNAPSHOT"
    }
}
