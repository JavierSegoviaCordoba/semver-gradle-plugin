hubdle {
    config {
        binaryCompatibilityValidator()
        analysis()
        documentation { //
            api()
        }
        explicitApi()
        languageSettings { //
            experimentalCoroutinesApi()
        }
        publishing()
    }
    gradle { //
        testKit()
    }
    kotlin {
        jvm {
            features {
                coroutines()
                jvmVersion(JavaVersion.VERSION_11)
                kotest()
            }
            test {
                dependencies { //
                    implementation(hubdle.kotest.property)
                }
            }
        }
    }
}
