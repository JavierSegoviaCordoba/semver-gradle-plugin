package com.javiersc.semver.project.gradle.plugin

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import io.kotest.assertions.throwables.shouldThrowAny
import io.kotest.matchers.collections.shouldContain
import kotlin.test.Test
import org.gradle.api.GradleException
import org.gradle.kotlin.dsl.apply

class VersionSchemesIntegrationTest : GradleProjectTest() {

    @Test
    fun `given a project with semver when calver is applied then it fails`() {
        gradleProjectTest {
            pluginManager.apply(SemverProjectPlugin::class)
            shouldThrowAny { pluginManager.apply(CalverProjectPlugin::class) }
                .causeMessages()
                .shouldContain(
                    "Calver and Semver cannot be applied to the same project (':'), " +
                        "apply only one of them"
                )
        }
    }

    @Test
    fun `given a project with calver when semver is applied then it fails`() {
        gradleProjectTest {
            pluginManager.apply(CalverProjectPlugin::class)
            shouldThrowAny { pluginManager.apply(SemverProjectPlugin::class) }
                .causeMessages()
                .shouldContain(
                    "Semver and Calver cannot be applied to the same project (':'), " +
                        "apply only one of them"
                )
        }
    }

    private fun Throwable.causeMessages(): List<String> =
        generateSequence(this, Throwable::cause)
            .filterIsInstance<GradleException>()
            .mapNotNull(Throwable::message)
            .toList()
}
