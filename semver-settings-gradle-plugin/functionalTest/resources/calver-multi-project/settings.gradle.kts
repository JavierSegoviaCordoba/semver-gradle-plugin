rootProject.name = "calver-multi-project"

plugins {
    id("com.javiersc.calver")
}

calver {
    tagPrefix.set("v")
}

include(":library-one")
