import org.gradle.plugin.compatibility.compatibility

// TODO: remove when Hubdle's `gradle { plugin { } }` applies it (JavierSegoviaCordoba/hubdle#1644)
plugins { //
    id("org.gradle.plugin-compatibility")
}

hubdle {
    config {
        analysis()
        coverage()
        documentation { api() }
        explicitApi()
        publishing()
    }
    kotlin {
        jvm {
            features { //
                jvmVersion(JavaVersion.VERSION_17)
                kotest()
            }

            main {
                dependencies {
                    api(projects.semverProjectGradlePlugin)
                    api(projects.semverSettingsGradlePlugin)
                }
            }
        }
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("SemverPlugin") {
                        id = "com.javiersc.semver"
                        displayName = "Semver"
                        description = "Manage project versions automatically with git tags"
                        implementationClass = "com.javiersc.semver.gradle.plugin.SemverPlugin"
                        compatibility {
                            features {
                                configurationCache = true
                                isolatedProjects = true
                            }
                        }
                        tags.set(
                            listOf(
                                "semver",
                                "semantic-versioning",
                                "semantic-version",
                                "git-tags",
                                "git-version",
                            )
                        )
                    }
                    create("CalverPlugin") {
                        id = "com.javiersc.calver"
                        displayName = "Calver"
                        description = "Manage project versions automatically with git tags and the calendar"
                        implementationClass = "com.javiersc.semver.gradle.plugin.CalverPlugin"
                        compatibility {
                            features {
                                configurationCache = true
                                isolatedProjects = true
                            }
                        }
                        tags.set(
                            listOf(
                                "calver",
                                "calendar-versioning",
                                "calendar-version",
                                "git-tags",
                                "git-version",
                            )
                        )
                    }
                }
            }

            pluginUnderTestDependencies(
                hubdle.android.tools.build.gradle,
                hubdle.jetbrains.kotlin.gradle.plugin,
            )
        }
    }
}
