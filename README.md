![Kotlin version](https://img.shields.io/badge/kotlin-2.5.0-blueviolet?logo=kotlin&logoColor=white)
[![MavenCentral](https://img.shields.io/maven-central/v/com.javiersc.semver/semver-gradle-plugin?label=MavenCentral)](https://repo1.maven.org/maven2/com/javiersc/semver/semver-gradle-plugin/)
[![Snapshot](https://img.shields.io/nexus/s/com.javiersc.semver/semver-gradle-plugin?server=https%3A%2F%2Foss.sonatype.org%2F&label=Snapshot)](https://oss.sonatype.org/content/repositories/snapshots/com/javiersc/semver/semver-gradle-plugin/)

[![Build](https://img.shields.io/github/actions/workflow/status/JavierSegoviaCordoba/semver-gradle-plugin/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/tree/main)
[![Coverage](https://img.shields.io/sonar/coverage/com.javiersc.gradle:semver-gradle-plugin?label=Coverage&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.gradle:semver-gradle-plugin)
[![Quality](https://img.shields.io/sonar/quality_gate/com.javiersc.gradle:semver-gradle-plugin?label=Quality&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.gradle:semver-gradle-plugin)
[![Tech debt](https://img.shields.io/sonar/tech_debt/com.javiersc.gradle:semver-gradle-plugin?label=Tech%20debt&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.gradle:semver-gradle-plugin)

# Semver Gradle Plugin

Set projects versions based on git tags and following semantic versioning.

Inspired on [Reckon](https://github.com/ajoberstar/reckon) but centered on supporting multi-project
versions and combine normal stages with `snapshot` stage.

### Apply the plugin

In order to support configuration cache or project isolation the plugin must be applied to each
project or using the settings plugin. Avoid using `allprojects` or `subprojects`.

```kotlin
// build.gradle.kts
plugins {
    id("com.javiersc.semver") version "$version"
}
```

It is possible to apply the plugin to all projects if the plugin is applied in the `settings.gradle`
or `settings.gradle.kts` file:

```kotlin
// settings.gradle.kts
plugins {
    id("com.javiersc.semver") version "$version"
}
```

### Examples

Check [documented examples](.docs/docs/examples)
or [test examples](semver-project-gradle-plugin/functionalTest/resources/examples) to understand
easily how it works.

### Usage

There are three project properties which the plugin uses to detect automatically the current version
based on the last tag in the current branch: `semver.stage`, `semver.scope` and `semver.tagPrefix`.

They can be set via CLI, for example:

```shell
./gradlew "-Psemver.stage=final" "-Psemver.scope=major" "-Psemver.tagPrefix=v"
```

- `semver.stage` indicates the stage to be changed, for example, `alpha`
- `semver.scope` indicates the scope to be changed, for example, `patch`
- `semver.tagPrefix` is used to know which version is going to be changed based on the tag prefix,
  for example `v`. If the projects have different tag prefix, it is necessary to disambiguate which
  version is going to be bumped.
- `semver.logOnlyOnRootProject` is used to log the version in the CLI only on the root project, by
  default it is `false`. It can be useful to avoid the version log in multi-project builds. It can
  be added to the root `gradle.properties` file to avoid passing it constantly via CLI.

Default values:

|                      | **default value** | **Optional** |
|----------------------|-------------------|--------------|
| stage                | `auto`            | Yes*         |
| scope                | `auto`            | Yes*         |
| tagPrefix            | `auto`            | Yes*         |
| logOnlyOnRootProject | `false`           | Yes*         |

> Depends on the use case*

#### Plugin extension

```kotlin
semver {
    isEnabled.set(true)
    tagPrefix.set("")
    commitsMaxCount.set(-1)
    gitDir.set(rootDir.resolve(".git"))
}
```

- Default values:

|                         | **default value**         |
|-------------------------|---------------------------|
| **isEnabled**           | `true`                    |
| **tagPrefix**           | ` `, empty string         |
| **commitsMaxCount**     | `-1`                      |
| **gitDir**              | `rootDir.resolve(".git")` |
| **mapVersion** function | _calculated version_      |

`tagPrefix` is used to asociate a project version with a tag prefix, and it allows having different
versions in multi-project builds.

An example can be setting the extension prefix to `v` in a specific project A and the last tags in
the last commit are: `v1.0.0` and `w3.0.1`. The project A version is `v1.0.0`. If a project B sets
the prefix to `w`, the project B version is `w3.0.1`.

In order to improve the performance on large repositories with a lot of commits, it is possible to
limit the number of commits to be checked via `commitsMaxCount`. By default, it is `-1` which means
that all commits are checked.

`semver` contains `commits: Provider<List<Commit>>` to get the commits in the current branch and the
associated tags to each one which can be useful in some use cases.

#### `semver.tagPrefix` project property via CLI or `gradle.properties` file

Tag prefix need to be configured. This can be done via the DSL
```Gradle Kotlin DSL
semver {
    tagPrefix = "v"
}
```

Or via this property if other part of the build query the version earlier.
```properties
semver.project.tagPrefix=v
```

> [!CAUTION]
> Do not confuse with `semver.tagPrefix` which is used to indicate which tag is getting bumped.

In order to activate the version bumping, it is necessary to select the tag via it's prefix:

```shell
"-Psemver.tagPrefix=v"
```

```properties
semver.tagPrefix=v
```

If they are projects with different prefixes and it is necessary to bump a project version, 
for example to `v3.0.2` from `v3.0.1`, the plugin needs to know which tag prefix is
going to be bumped, so `semver.tagPrefix` property is the solution to that problem.

To get it working:

```shell
./gradlew "-Psemver.scope=patch" "-Psemver.tagPrefix=v"
```

While project version tag is usually configured via the DSL, sometime other third-party 
plugins may require the version in configuration phase. In that case it is possible 
to set the project tag prefix via Gradle property:

```properties
semver.project.tagPrefix=v
```

As it can be useful to change the number of commits to be checked, it is possible to set it via
properties too:

```properties
semver.commitsMaxCount=100
```

Or in the CLI:

```shell
./gradlew "-Psemver.commitsMaxCount=100"
```

##### Map the version

The `semver` extension has a `mapVersion` function which allows to map the version easily:

```kotlin
// if last tag is v3.0.1, and the Kotlin version is 1.9.0,
// the version will be `v3.0.1+1.9.0`
semver {
    tagPrefix.set("v")
    mapVersion { gradleVersion: GradleVersion ->
        val kotlinVersion: String = getKotlinPluginVersion()
        "${gradleVersion.copy(metadata = kotlinVersion)}"
    }
}
```

##### Override the version

```kotlin
semver {
    mapVersion { "1.0.0" }
}
```

##### Additional notes

###### Empty tag prefix for all projects

> If all projects are not using a tag prefix, or in other words, the tag prefix is empty, both the
> property in the extension and the project property via CLI or `gradle.properties` file are
> irrelevant.

###### Same tag prefix for all projects

> If all projects share a tag prefix, it is easier to set it in the root project `gradle.properties`
> file instead of passing it constantly via CLI.

### Version types

The whole format can be:

```text
<major>.<minor>.<patch>[-<stage>.<num>][.<commits number>+<hash>][+<metadata>]
```

#### Final

- Format: `<major>.<minor>.<patch>`
- Example: `1.0.0`

#### Significant

- Format: `<major>.<minor>.<patch>[-<stage>.<num>]`
- Example: `1.0.0-alpha.1`

#### Insignificant

- Format:
    - Clean repository: `<major>.<minor>.<patch>[-<stage>.<num>][.<commits number>+<hash>]`
    - Dirty repository: `<major>.<minor>.<patch>[-<stage>.<num>][.<commits number>+<DIRTY>]`

- Examples:
    - `1.0.0.4+26f0484`
    - `1.0.0.4+DIRTY`

> It is used the `DIRTY` suffix instead of a timestamp in order to avoid issues with any Gradle
> cache.

#### Snapshot

- Format: `<major>.<minor>.<patch>-SNAPSHOT`
- Example: `1.0.0-SNAPSHOT`

### Stages

To change between stages, use the Gradle project property `-Psemver.stage=<stage>`

There are reserved stages that can be used to create certain versions:

- `final`: It creates a version without a suffix stage, for example, `1.0.1`.
- `auto`: It calculates automatically the next stage based on the previous stage.
- `snapshot`: It generate the next snapshot version, for example, `1.0.1-SNAPSHOT`.

```properties
# gradle.properties
semver.tagPrefix=v
```

```shell
# Last tag = v1.0.0-alpha.1
./gradlew "-Psemver.stage=alpha" # v1.0.0-alpha.2
./gradlew "-Psemver.stage=beta" # v1.0.0-beta.1
./gradlew "-Psemver.stage=rc" # v1.0.0-rc.1
./gradlew "-Psemver.stage=snapshot" # v1.0.1-SNAPSHOT (uses the next patch version)
./gradlew "-Psemver.stage=final" # v1.0.0
./gradlew "-Psemver.stage=auto" # v1.0.0-alpha.2

# Last tag = v1.0.0
./gradlew "-Psemver.stage=alpha" # v1.0.1-alpha.1
./gradlew "-Psemver.stage=beta" # v1.0.1-beta.1
./gradlew "-Psemver.stage=rc" # v1.0.1-rc.1
./gradlew "-Psemver.stage=snapshot" # v1.0.1-SNAPSHOT (still uses the same patch version)
./gradlew "-Psemver.stage=final" # v1.0.1
./gradlew "-Psemver.stage=auto" # v1.0.1
```

The stage order is based on the Gradle official rules, some samples are:

- If both are non-numeric, the parts are compared alphabetically, in a case-sensitive manner:
  `1.0.0-ALPHA.1` < `1.0.0-BETA.1` < `1.0.0-alpha.1` < `1.0.0-beta.1`.
- `dev` is considered lower than any non-numeric
  part: `1.0.0-dev.1` < `1.0.0-ALPHA.1` < `1.0.0-alpha.1` < `1.0.0-rc.1`.
- The strings `rc`, `snapshot`, `final`, `ga`, `release` and `sp` are considered higher than any
  other string part (sorted in this order): `1.0.0-zeta.1` < `1.0.0-rc.1` < `1.0.0-snapshot` <
  `1.0.0-ga.1` < `1.0.0-release.1` < `1.0.0-sp.1` < `1.0.0`.
- These particular values are NOT case-sensitive, as opposed to regular string parts and do not
  depend on the separator used around them: `1.0.0-RC.1` == `1.0.0-rc.1`.

Gradle's docs can be
found [here](https://docs.gradle.org/current/userguide/single_versions.html#version_ordering)

### Scopes

To change between scopes, use the Gradle property `-Psemver.scope=<scope>`

The scope has to be one of `major`, `minor`, `patch` or `auto`.

```properties
# gradle.properties
semver.tagPrefix=v
```

```shell
# Last tag = v1.0.0-alpha.1
./gradlew "-Psemver.scope=major" # v2.0.0
./gradlew "-Psemver.scope=minor" # v1.1.0
./gradlew "-Psemver.scope=patch" # v1.0.1
./gradlew "-Psemver.scope=auto" # v1.0.0-alpha.2 (uses the next num version)

# Last tag = v1.0.0
./gradlew "-Psemver.scope=major" # v2.0.0
./gradlew "-Psemver.scope=minor" # v1.1.0
./gradlew "-Psemver.scope=patch" # v1.0.1
./gradlew "-Psemver.scope=auto" # v1.0.1 (uses the next patch version)
```

### Combine stages and scopes

```properties
# gradle.properties
semver.tagPrefix=v
```

```shell
# Last tag = v1.0.0-alpha.1
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=major" # v2.0.0-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=major" # v2.0.0-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=major" # v2.0.0-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=major" # v2.0.0
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=major" # v2.0.0-SNAPSHOT
./gradlew "-Psemver.stage=auto" "-Psemver.scope=auto" # v1.0.0-alpha.2

# Last tag = v1.0.0-alpha.1
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=minor" # v1.1.0-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=minor" # v1.1.0-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=minor" # v1.1.0-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=minor" # v1.1.0
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=minor" # v1.1.0-SNAPSHOT

# Last tag = v1.0.0-alpha.1
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=patch" # v1.0.1-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=patch" # v1.0.1-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=patch" # v1.0.1-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=patch" # v1.0.1
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=patch" # v1.0.1-SNAPSHOT

# Last tag = v1.0.0-alpha.1
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=auto" # v1.0.0-alpha.2
./gradlew "-Psemver.stage=beta" "-Psemver.scope=auto" # v1.0.1-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=auto" # v1.0.1-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=auto" # v1.0.1
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=auto" # v1.0.1-SNAPSHOT

# Last tag = v1.0.0
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=major" # v2.0.0-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=major" # v2.0.0-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=major" # v2.0.0-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=major" # v2.0.0
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=major" # v2.0.0-SNAPSHOT
./gradlew "-Psemver.stage=auto" "-Psemver.scope=auto" # v1.0.1

# Last tag = v1.0.0
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=minor" # v1.1.0-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=minor" # v1.1.0-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=minor" # v1.1.0-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=minor" # v1.1.0
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=minor" # v1.1.0-SNAPSHOT

# Last tag = v1.0.0
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=patch" # v1.0.1-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=patch" # v1.0.1-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=patch" # v1.0.1-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=patch" # v1.0.1
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=patch" # v1.0.1-SNAPSHOT

# Last tag = v1.0.0
./gradlew "-Psemver.stage=alpha" "-Psemver.scope=auto" # v1.0.1-alpha.1
./gradlew "-Psemver.stage=beta" "-Psemver.scope=auto" # v1.0.1-beta.1
./gradlew "-Psemver.stage=rc" "-Psemver.scope=auto" # v1.0.1-rc.1
./gradlew "-Psemver.stage=final" "-Psemver.scope=auto" # v1.0.1
./gradlew "-Psemver.stage=snapshot" "-Psemver.scope=auto" # v1.0.1-SNAPSHOT
```

### Tasks

There are three tasks:

- `printSemver`: Prints the tag in CLI and create a file in `build/semver/version.txt` which has two
  lines; the version without the tag and the version including the tag.
- `createSemverTag`. Creates a git tag.
- `pushSemverTag`. Creates and pushes a git tag to the remote.

You can combine them with any `semver` project properties to ensure the correct tag version is
printed, created or pushed.

`pushSemverTag` can use a specific remote if the Gradle property `semver.remote` is set. If it is
not set, `origin` is used if it exists, if not, the first remote by name is used. If there is no
remote, the task fails.

Samples:

```shell
./gradlew createSemverTag

./gradlew createSemverTag "-Psemver.stage=alpha"

./gradlew pushSemverTag

./gradlew pushSemverTag "-Psemver.stage=alpha"
```

### Set versions without `DIRTY` suffix on dirty repositories

By default, if the repository status is not clean, the version shows the suffix `DIRTY` but that can
be avoided by setting the Gradle property `semver.checkClean`.

For example, if the last tag is `1.0.0`, there are 23 commits between that tag and the last commit
and the repo is not clean:

```shell
./gradlew "-Psemver.stage=final" "-Psemver.scope=patch"

semver: 1.0.0.23+DIRTY
```

```shell
./gradlew "-Psemver.stage=final" "-Psemver.scope=patch" "-Psemver.checkClean=false"
semver: 1.0.1
```

```shell
./gradlew "-Psemver.checkClean=false"
semver: 1.0.0.23+1a2cd5b2 # 1a2cd5b2 is the last commit hash
```

### FAQ

#### Included builds support

The plugin supports included builds, but it is necessary to specify the `.git` directory as there is
no reliable way to get the `.git` directory from the main build in the included build.

There are two ways to specify the `.git` directory

- On all projects `build.gradle.kts`
- In the `settings.gradle.kts`

Example for the next project structure:

```markdown
root/
├── settings.gradle.kts
└── build-logic/
    └── settings.gradle.kts
```

Specify the `.git` directory in the `build-logic/settings.gradle.kts` file:

```kotlin
semver {
    gitDir.set(rootDir.parentFile.resolve(".git"))
}
```

---

#### `mapVersion` function workaround on Groovy

Due to calling `mapVersion` in Groovy, it is possible to get the error:

- https://github.com/gradle/gradle/issues/30830

```
Could not serialize value of type $Proxy96
```

Being `96` a random number.

The *workaround* is:

```groovy
class SemverWorkaround {
    static mapper = new VersionMapper() {
        @Override
        String map(GradleVersion gradleVersion) {
            "2.0.0"
        }
    }
}

semver {
    mapVersion SemverWorkaround.mapper
}
```

It works on settings and project script files.

---

## Calver

The `com.javiersc.calver` plugin manages product versions with calendar versioning, reusing
everything from semver: tag prefix, stages, tasks, extension options, GitHub options and the
insignificant and `DIRTY` suffixes. The properties, extension and tasks use `calver` instead of
`semver`: `calver.stage`, `calver.tagPrefix`, `calver { }`, `printCalver`, `writeCalver`,
`createCalverTag` and `pushCalverTag`.

```kotlin
plugins {
    id("com.javiersc.calver") version "$version"
}
```

The format is `<year>.<month>.<micro>[-<stage>.<num>]`, without leading zeros, for example
`2026.12.0`, `2026.12.1` or `2027.1.0-rc.1`. The year and the month are taken from the HEAD commit
committer date in UTC, so the same commit always has the same version. `micro` starts at `0` every
month and it is increased in each release of the same month. There are no scopes.

When the month of the HEAD commit is not the month of the last tag, the next version moves to the
new month, even if a pre-release is in progress:

```shell
# Last tag = v2026.12.0-alpha.1
                                         # HEAD in December      # HEAD in January 2027
./gradlew "-Pcalver.stage=alpha"         # v2026.12.0-alpha.2    # v2027.1.0-alpha.1
./gradlew "-Pcalver.stage=beta"          # v2026.12.0-beta.1     # v2027.1.0-beta.1
./gradlew "-Pcalver.stage=rc"            # v2026.12.0-rc.1       # v2027.1.0-rc.1
./gradlew "-Pcalver.stage=snapshot"      # v2026.12.0-SNAPSHOT   # v2027.1.0-SNAPSHOT
./gradlew "-Pcalver.stage=final"         # v2026.12.0            # v2027.1.0
./gradlew "-Pcalver.stage=auto"          # v2026.12.0-alpha.2    # v2027.1.0-alpha.1

# Last tag = v2026.12.0
                                         # HEAD in December      # HEAD in January 2027
./gradlew "-Pcalver.stage=alpha"         # v2026.12.1-alpha.1    # v2027.1.0-alpha.1
./gradlew "-Pcalver.stage=snapshot"      # v2026.12.1-SNAPSHOT   # v2027.1.0-SNAPSHOT
./gradlew "-Pcalver.stage=final"         # v2026.12.1            # v2027.1.0
./gradlew "-Pcalver.stage=auto"          # v2026.12.1            # v2027.1.0
```

Without a stage, the version is the last tag with the commits and the hash, as semver does, for
example `2026.12.0.4+26f0484`. If there are no tags, the base version is the month of the HEAD
commit, so the first `createCalverTag` creates, for example, `v2026.12.0`.

`com.javiersc.semver` and `com.javiersc.calver` cannot be applied to the same project, the build
fails if both are.

## Gradle Declarative

> [!WARNING]
> Gradle Declarative (XDL) is experimental, and it requires Gradle 9.10.

The `com.javiersc.semver.declarative` plugin adds the `semver` and `calver` blocks:

```
// settings.gradle.xdl
settings {
  plugins [
    { id "com.javiersc.semver.declarative" version "$version" },
  ]
  semver {
    tagPrefix "v"
  }
}
```

In `settings`, the block configures every project. Both blocks have the same properties:

| **Property**      | **Default value** |
|-------------------|-------------------|
| `enabled`         | `true`            |
| `gitDir`          | `.git`            |
| `commitsMaxCount` | _all of them_     |
| `tagPrefix`       | _empty_           |
| `mapVersions`     | _no rules_        |

### Use the blocks inside other plugins

A plugin accepts both blocks, in projects or in settings, when its schema has the `HasVersioning`
trait:

```
// library.xdls
package com.example.library

import com.javiersc.semver.declarative.dsl

root Library with HasVersioning {
  library {}
}
```

```
// com.example.library.xdl
plugin {
  plugins ["com.javiersc.semver.declarative"]
}
```

Then, each project can have its own version:

```
// build.gradle.xdl
library {
  semver {
    tagPrefix "v"
  }
}
```

The block of a project replaces the one in the settings, with all its properties. A project cannot
disable the versioning, or change between `semver` and `calver`, if it is enabled in the settings.

### Map the version

`mapVersions` is a list of rules, and only the first one that matches is applied:

```
semver {
  tagPrefix "v"
  mapVersions [
    {
      any {
        stageName "SNAPSHOT"
        gradleProperties [{ name "kotlinVersion" contains "dev" }]
      }
      version {
        keep [:major, :minor, :patch]
        metadata [GradleProperty { name "kotlinVersion" }, "SNAPSHOT"]
      }
    },
  ]
}
```

If the calculated version is `1.2.4-SNAPSHOT` and `kotlinVersion` is `2.4.0`, the version is
`1.2.4+2.4.0-SNAPSHOT`.

A rule matches when its three groups match, and a rule without groups always matches:

- `all`: every condition matches
- `any`: at least one condition matches
- `none`: no condition matches

The conditions are:

| **Condition**                             | **Matches when**                                     |
|-------------------------------------------|------------------------------------------------------|
| `version`                                 | The calculated version passes the text checks        |
| `major`, `minor`, `patch`                 | The number is the same                               |
| `stageName`, `stageNumber`                | The stage has that name or that number               |
| `has`                                     | The version has the part, for example `[:stage]`     |
| `gradleProperties`, `environmentVariables`| The value exists and passes the text checks, if any  |

The text checks are `equalTo`, `contains`, `startsWith`, `endsWith` and `matches`, which is a regular
expression for the whole text.

The `version` of a rule has:

- `keep`: the parts of the calculated version to keep, all of them by default
- `major`, `minor`, `patch`, `stage`, `commits`, `hash` and `metadata`: the new values, which can be a
  literal or a `GradleProperty`. The values of `metadata` are joined with `-`

## License

```
Copyright 2024 Javier Segovia Córdoba

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
