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
                    api(projects.semverProjectGradlePlugin)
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
}

tasks.withType<PluginUnderTestMetadata>().configureEach { //
    pluginClasspath.from(pluginUnderTestClasspath)
}
