package com.javiersc.semver.project.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.internal.DefaultTagPrefix
import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.valuesources.CommitsValueSource
import java.io.File
import kotlin.reflect.KClass
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.plugins.ExtraPropertiesExtension
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import org.gradle.kotlin.dsl.getByName
import org.gradle.kotlin.dsl.property

public abstract class VersionExtension
internal constructor(objects: ObjectFactory, providers: ProviderFactory) {

    public val isEnabled: Property<Boolean> = objects.property<Boolean>().convention(true)

    public abstract val gitDir: DirectoryProperty

    public val commitsMaxCount: Property<Int> = objects.property<Int>().convention(-1)

    public val commits: Provider<List<Commit>> =
        CommitsValueSource.register(
            providers = providers,
            gitDir = gitDir,
            commitsMaxCount = commitsMaxCount,
        )

    public val tagPrefix: Property<String> = objects.property<String>().convention(DefaultTagPrefix)

    internal val versionMapper: Property<VersionMapper> =
        objects
            .property<VersionMapper>()
            .convention(VersionMapper { version -> version.toString() })

    public fun mapVersion(transform: VersionMapper) {
        versionMapper.set(transform)
    }
}

internal fun Project.registerVersionExtension(
    scheme: VersionScheme,
    type: KClass<out VersionExtension>,
) {
    val extension: VersionExtension = extensions.create(scheme.id, type.java)
    val gitDir: Provider<File> = provider { rootDir.resolve(".git") }
    extension.gitDir.fileProvider(gitDir)
    applyVersionExtensionDefaults(scheme, extension)
}

/**
 * Registers the values this project's [VersionExtension] of [scheme] starts with, used by the
 * settings plugin before it applies the project plugin. They are applied as soon as the extension
 * is created, before the project plugin reads them (for example `isEnabled`). They are stored in
 * the project itself, so it works with Isolated Projects.
 */
internal fun Project.registerVersionExtensionDefaults(
    scheme: VersionScheme,
    defaults: Action<VersionExtension>,
) {
    extensions.extraProperties.set(scheme.extensionDefaultsKey, defaults)
}

private fun Project.applyVersionExtensionDefaults(
    scheme: VersionScheme,
    extension: VersionExtension,
) {
    val extra: ExtraPropertiesExtension = extensions.extraProperties
    if (!extra.has(scheme.extensionDefaultsKey)) return
    @Suppress("UNCHECKED_CAST")
    val defaults = extra.get(scheme.extensionDefaultsKey) as Action<VersionExtension>
    defaults.execute(extension)
}

private val VersionScheme.extensionDefaultsKey: String
    get() = "com.javiersc.semver.$id.extensionDefaults"

internal fun Project.versionExtension(scheme: VersionScheme): VersionExtension =
    extensions.getByName<VersionExtension>(scheme.id)
