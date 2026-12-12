rootProject.name = "multi-project-disabled"

plugins {
    id("com.javiersc.semver")
}

semver {
    isEnabled.set(false)
}

include(":library-one")
