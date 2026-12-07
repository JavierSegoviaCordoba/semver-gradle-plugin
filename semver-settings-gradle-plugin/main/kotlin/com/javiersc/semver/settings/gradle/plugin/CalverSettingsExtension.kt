package com.javiersc.semver.settings.gradle.plugin

import javax.inject.Inject
import org.gradle.api.model.ObjectFactory

public abstract class CalverSettingsExtension @Inject constructor(objects: ObjectFactory) :
    VersionSettingsExtension(objects) {

    public companion object {

        public const val ExtensionName: String = "calver"
    }
}
