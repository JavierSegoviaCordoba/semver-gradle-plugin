package com.javiersc.semver.declarative.gradle.plugin.internal.rules

import java.io.Serializable

internal data class TextMatcher(
    val equalTo: String? = null,
    val contains: String? = null,
    val startsWith: String? = null,
    val endsWith: String? = null,
    val regex: Regex? = null,
) : Serializable {

    fun matches(text: String): Boolean =
        (equalTo == null || text == equalTo) &&
            (contains == null || contains in text) &&
            (startsWith == null || text.startsWith(startsWith)) &&
            (endsWith == null || text.endsWith(endsWith)) &&
            (regex == null || regex.matches(text))
}
