package com.javiersc.semver.declarative.gradle.plugin.internal

import com.javiersc.semver.declarative.dsl.VersioningOptions

private const val DEFAULT_GIT_DIR: String = ".git"
private const val ALL_COMMITS: Int = -1

internal val VersioningOptions.gitDirOrDefault: String
    get() = gitDir().getOrElse(DEFAULT_GIT_DIR)

internal val VersioningOptions.commitsMaxCountOrDefault: Int
    get() = commitsMaxCount().getOrElse(ALL_COMMITS)
