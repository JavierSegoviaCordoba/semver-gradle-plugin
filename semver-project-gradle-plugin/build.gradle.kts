import org.gradle.plugin.devel.tasks.PluginUnderTestMetadata

hubdle {
    config {
        binaryCompatibilityValidator()
        analysis()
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

            integrationTest {
                dependencies { //
                    implementation(hubdle.eclipse.jgit)
                }
            }

            functionalTest {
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
        plugin()
    }
}

// TODO: Remove when the Gradle TestKit plugin doesn't create a cycle between the
//  `installForFunctionalTest` tasks, its functional tests apply the plugins of
//  `semver-gradle-plugin`, which depends on this project
val pluginUnderTestClasspath: Configuration by configurations.creating

dependencies { //
    pluginUnderTestClasspath(projects.semverGradlePlugin)
    pluginUnderTestClasspath(hubdle.android.tools.build.gradle)
    pluginUnderTestClasspath(hubdle.jetbrains.kotlin.gradle.plugin)
}

tasks.withType<PluginUnderTestMetadata>().configureEach { //
    pluginClasspath.from(pluginUnderTestClasspath)
}

tasks.withType<Test>().configureEach {
    environment("GIT_COMMITTER_NAME", "semver")
    environment("GIT_COMMITTER_EMAIL", "semver@javiersc.com")

    // Tests never write to the real GitHub Actions files, even when they run on GitHub Actions
    val githubDir: File = layout.buildDirectory.dir("tmp/$name/github").get().asFile
    environment("GITHUB_OUTPUT", githubDir.resolve("output").path)
    environment("GITHUB_ENV", githubDir.resolve("env").path)
}
