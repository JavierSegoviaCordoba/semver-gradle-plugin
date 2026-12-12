plugins {
    id("com.javiersc.semver")
}

semver {
    isEnabled.set(false)
}

tasks.register("printProjectVersion") {
    val projectVersion: String = "${project.version}"
    doLast { println("Project version: $projectVersion") }
}
