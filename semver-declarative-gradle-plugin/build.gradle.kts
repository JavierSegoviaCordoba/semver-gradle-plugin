plugins { //
    id("xdl-gradle-plugin")
}

val generatedDir: Provider<Directory> = layout.buildDirectory.dir("generated/main")

val xdlCodegen: TaskProvider<Task> = tasks.named("xdlCodegen")

xdlCodegen.configure {
    val schemasDir: DirectoryProperty = property("schemasDir") as DirectoryProperty
    schemasDir.set(layout.projectDirectory.dir("main/xdl"))
    val outputDir: DirectoryProperty = property("outputDir") as DirectoryProperty
    outputDir.set(generatedDir)
}

val xdlConsumers: Set<String> =
    setOf("compileJava", "compileKotlin", "processResources", "sourcesJar", "kotlinSourcesJar")

tasks
    .named { name: String -> name in xdlConsumers }
    .configureEach { //
        dependsOn(xdlCodegen)
    }

hubdle {
    config {
        binaryCompatibilityValidator()
        analysis()
        documentation { //
            api()
        }
        explicitApi()
        publishing()
    }

    gradle { //
        plugin()
    }

    kotlin {
        jvm {
            features { //
                jvmVersion(JavaVersion.VERSION_17)
                kotest()
            }

            main {
                kotlin.srcDir(generatedDir.map { dir: Directory -> dir.dir("java") })
                dependencies { //
                    api(projects.semverGradlePlugin)
                }
            }

            functionalTest {
                dependencies {
                    implementation(hubdle.eclipse.jgit)
                    implementation(testFixtures(projects.semverProjectGradlePlugin))
                }
            }
        }
    }
}
