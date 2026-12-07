package com.javiersc.semver.project.gradle.plugin.internal

internal enum class VersionScheme(val id: String) {
    Semver("semver"),
    Calver("calver");

    val title: String
        get() = id.replaceFirstChar(Char::uppercaseChar)

    val printTaskName: String
        get() = "print$title"

    val writeTaskName: String
        get() = "write$title"

    val createTagTaskName: String
        get() = "create${title}Tag"

    val pushTagTaskName: String
        get() = "push${title}Tag"
}
