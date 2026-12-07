package com.javiersc.semver.project.gradle.plugin.internal

import com.javiersc.gradle.version.GradleVersion
import org.gradle.api.Project

internal fun Project.checkScopeCorrectness(scheme: VersionScheme) {
    val scope = scopeProperty(scheme).orNull
    check(scope in Scope.entries.map(Scope::toString) || scope.isNullOrBlank()) {
        "`scope` value must be one of ${Scope.entries.map(Scope::toString)} or empty"
    }
}

internal fun checkVersionIsHigherOrSame(
    version: String,
    lastVersionInCurrentBranch: GradleVersion,
) {
    GradleVersion.safe(version).getOrNull()?.let { calculatedVersion ->
        check(calculatedVersion >= lastVersionInCurrentBranch) {
            "The next version($calculatedVersion) should be higher or the same as the current " +
                "one($lastVersionInCurrentBranch)"
        }
    }
}
