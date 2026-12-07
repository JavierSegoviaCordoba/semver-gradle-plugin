@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")

package com.javiersc.semver.settings.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.VersionExtension
import com.javiersc.semver.project.gradle.plugin.VersionMapper
import com.javiersc.semver.project.gradle.plugin.internal.DefaultTagPrefix
import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import java.io.File
import kotlin.reflect.KClass
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.initialization.Settings
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByName
import org.gradle.kotlin.dsl.property

public abstract class VersionSettingsExtension internal constructor(objects: ObjectFactory) {

    public val isEnabled: Property<Boolean> = objects.property<Boolean>().convention(true)

    public abstract val gitDir: DirectoryProperty

    public val commitsMaxCount: Property<Int> = objects.property<Int>().convention(-1)

    public val tagPrefix: Property<String> = objects.property<String>().convention(DefaultTagPrefix)

    internal val versionMapper: Property<VersionMapper> =
        objects
            .property<VersionMapper>()
            .convention(VersionMapper { version -> version.toString() })

    public fun mapVersion(transform: VersionMapper) {
        versionMapper.set(transform)
    }
}

internal fun Settings.configureVersionScheme(
    scheme: VersionScheme,
    type: KClass<out VersionSettingsExtension>,
    pluginId: String,
) {
    val settingsExtension: VersionSettingsExtension = extensions.create(scheme.id, type.java)
    val gitDir: Provider<File> = providers.provider { rootDir.resolve(".git") }
    settingsExtension.gitDir.fileProvider(gitDir)

    gradle.beforeProject { project ->
        project.pluginManager.apply(pluginId)
        project.pluginManager.withPlugin(pluginId) {
            val extension: VersionExtension =
                project.extensions.getByName<VersionExtension>(scheme.id)
            extension.isEnabled.set(settingsExtension.isEnabled)
            extension.gitDir.set(settingsExtension.gitDir)
            extension.commitsMaxCount.set(settingsExtension.commitsMaxCount)
            extension.tagPrefix.set(settingsExtension.tagPrefix)
            extension.versionMapper.set(settingsExtension.versionMapper)
        }
    }
}
