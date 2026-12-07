package com.javiersc.semver.project.gradle.plugin

import com.javiersc.semver.project.gradle.plugin.internal.DefaultTagPrefix
import com.javiersc.semver.project.gradle.plugin.internal.VersionScheme
import com.javiersc.semver.project.gradle.plugin.valuesources.CommitsValueSource
import java.io.File
import kotlin.reflect.KClass
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.model.ObjectFactory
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
}

internal fun Project.versionExtension(scheme: VersionScheme): VersionExtension =
    extensions.getByName<VersionExtension>(scheme.id)
