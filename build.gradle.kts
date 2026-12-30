plugins { //
    alias(libs.plugins.javiersc.hubdle)
}

hubdle {
    config {
        analysis()
        binaryCompatibilityValidator()
        documentation {
            api()
            changelog()
            readme { //
                badges()
            }
            site()
        }
    }
}

subprojects {
    tasks
        .named { name: String -> name == "logLinkDokkaGeneratePublicationHtml" }
        .configureEach { //
            notCompatibleWithConfigurationCache("Dokka fails to store it with Gradle 9.10")
        }
}
