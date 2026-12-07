package com.javiersc.semver.project.gradle.plugin

import javax.inject.Inject
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ProviderFactory

public abstract class CalverExtension
@Inject
constructor(objects: ObjectFactory, providers: ProviderFactory) :
    VersionExtension(objects, providers) {

    public companion object {

        public const val ExtensionName: String = "calver"
    }
}
