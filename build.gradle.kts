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
