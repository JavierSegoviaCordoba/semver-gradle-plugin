package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import java.io.Serializable
import org.gradle.api.GradleException

internal sealed interface VersionValue : Serializable {

    val text: String

    val number: Int
        get() = text.toIntOrNull() ?: throw GradleException("'$text' is not a number")

    data class Literal(override val text: String) : VersionValue

    data class Property(private val name: String, private val value: String?) : VersionValue {
        override val text: String
            get() =
                value
                    ?: throw GradleException(
                        "The Gradle property '$name' is used in 'mapVersions' but it does not exist"
                    )

        override val number: Int
            get() =
                text.toIntOrNull()
                    ?: throw GradleException(
                        "The Gradle property '$name' is used as a number in 'mapVersions' but it " +
                            "is '$text'"
                    )
    }
}
