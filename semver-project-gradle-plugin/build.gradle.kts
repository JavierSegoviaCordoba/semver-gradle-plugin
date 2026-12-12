hubdle {
    config {
        analysis()
        coverage()
        documentation { //
            api()
        }
        explicitApi()
        publishing {
            gradlePortal { //
                isEnabled = false
            }
        }
    }
    kotlin {
        jvm {
            features { //
                jvmVersion(JavaVersion.VERSION_17)
                kotest()
            }

            main {
                dependencies {
                    api(projects.gradleVersion)
                }
            }

            test {
                dependencies { //
                    implementation(hubdle.eclipse.jgit)
                }
            }

            testIntegration {
                dependencies { //
                    implementation(hubdle.eclipse.jgit)
                }
            }

            testFunctional {
                dependencies { //
                    implementation(hubdle.eclipse.jgit)
                }
            }

            testFixtures {
                dependencies { //
                    implementation(hubdle.eclipse.jgit)
                }
            }
        }
    }

    gradle {
        plugin {
            pluginUnderTestDependencies(
                hubdle.android.tools.build.gradle,
                hubdle.jetbrains.kotlin.gradle.plugin,
                projects.semverGradlePlugin,
                projects.semverProjectGradlePlugin,
                projects.semverSettingsGradlePlugin,
            )
        }
    }
}

tasks.withType<Test>().configureEach {
    environment("GIT_COMMITTER_NAME", "semver")
    environment("GIT_COMMITTER_EMAIL", "semver@javiersc.com")

    // Tests never write to the real GitHub Actions files, even when they run on GitHub Actions
    val githubDir: File = layout.buildDirectory.dir("tmp/$name/github").get().asFile
    environment("GITHUB_OUTPUT", githubDir.resolve("output").path)
    environment("GITHUB_ENV", githubDir.resolve("env").path)
}
