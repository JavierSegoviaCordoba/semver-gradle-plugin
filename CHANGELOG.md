# Changelog

## [Unreleased]

### Added

- `com.javiersc.semver.declarative` plugin, which adds the `semver` and `calver` blocks to Gradle Declarative (XDL). It requires Gradle 9.10

### Changed

### Deprecated

### Fixed

- The Gradle Plugin Portal tags, which can't contain spaces

### Removed

### Updated

- `gradle -> 9.10.0-milestone-3`

## [0.10.0] - 2026-12-13

### Added

- `com.javiersc.calver` plugin for calendar versioning, `<year>.<month>.<micro>[-<stage>.<num>]`, based on the HEAD commit committer date in UTC

### Changed

- Minimum required Java version to 17
- Git CLI is used instead of JGit, if `git` is not available in the `PATH`, a warning is shown and the version is `[undefined]`
- The extensions and tasks extend `VersionExtension`, `VersionSettingsExtension`, `PrintVersionTask`, `WriteVersionTask`, `CreateVersionTagTask` and `PushVersionTagTask`

### Fixed

- version calculation in linked git worktrees
- `pushSemverTag` did not push the tag when `createSemverTag` ran in the same build

### Updated

- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.23.0`
- `gradle -> 9.9.4`

## [0.9.0] - 2025-08-17

### Changed

- `gitDir` type from `RegularFileProperty` to `DirectoryProperty`

### Fixed

- included build support

### Updated

- `gradle -> 9.0.0`
- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.14.2`

## [0.8.0] - 2024-10-09

### Removed

- plugin id `com.javiersc.semver.project`
- plugin id `com.javiersc.semver.settings`

### Updated

- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.7.12`

## [0.7.1] - 2024-09-26

### Fixed

- commit number not being null

### Removed

- unnecessary call to `Git` in `GitCache`

### Updated

- `gradle -> 8.10.2`
- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.7.11`

## [0.7.0] - 2024-08-16

### Removed

- `GitData` from `mapVersion` function due performance issues
- unnecessary mapping when registering the `VersionValueSource`

### Updated

- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.7.5`

## [0.6.2] - 2024-08-15

### Fixed

- mapping version happening too late

### Removed

- previous fixes for calculated and metadata versions

### Updated

- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.7.3`

## [0.6.1] - 2024-08-15

### Fixed

- crash due metadata by checking versions in configuration phase instead of execution phase 

### Updated

- `gradle -> 8.10`

## [0.6.0] - 2024-08-13

### Added

- Log the version only on the root project via `semver.logOnlyOnRootProject` property

### Updated

- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.7.2`
- `gradle -> 8.9`

## [0.5.1] - 2024-03-29

### Fixed

- `is*` extensions

### Updated

- `gradle -> 8.7`
- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.6.5`

## [0.5.0] - 2024-02-10

### Added

- `mapVersion` which expose `GitData` to `semver` extension
- `mapVersion` to `semver` extension
- `version` to `semver` extension
- `map` function to `LazyVersion`
- follow Gradle version ordering
- settings plugin to apply semver plugin to all projects
- `gitDir` property to `SemverExtension`
- `printSemver` task depends on `prepareKotlinIdeaImport` task
- `commits: Provider<Commit>` to `SemverExtension`
- `commitsMaxCount: Provider<Int>` to `SemverExtension`
- `semver.commitsMaxCount` property

### Changed

- `Version` to `GradleVersion`
- plugin id from `com.javiersc.semver.gradle.plugin` to `com.javiersc.semver`
- `com.javiersc.semver:semver-core` dependency from `implementation` to `api`

### Fixed

- GitHub output and environment variables in the `printSemver` task
- the stage `SNAPSHOT` is not appended at the end of the version in all cases
- `metadata` doesn't allow `.`, `-`, or `_` characters
- multiple regexes invalidating valid versions
- default logger uses `LIFECYCLE` instead of `QUIET`

### Removed

- `LazyVersion`

### Updated

- `com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin -> 0.6.2`
- `gradle -> 8.6`
- `org.eclipse.jgit:org.eclipse.jgit -> 6.5.0.202303070854-r`
- `com.javiersc.semver:semver-core -> 0.1.0-beta.13`

[Unreleased]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.10.0...HEAD

[0.10.0]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.9.0...0.10.0

[0.9.0]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.8.0...0.9.0

[0.8.0]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.7.1...0.8.0

[0.7.1]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.7.0...0.7.1

[0.7.0]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.6.2...0.7.0

[0.6.2]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.6.1...0.6.2

[0.6.1]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.6.0...0.6.1

[0.6.0]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.5.1...0.6.0

[0.5.1]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/compare/0.5.0...0.5.1

[0.5.0]: https://github.com/JavierSegoviaCordoba/semver-gradle-plugin/commits/0.5.0
