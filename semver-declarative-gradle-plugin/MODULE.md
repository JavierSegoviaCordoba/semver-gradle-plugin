# Module semver-declarative-gradle-plugin

The `semver` and `calver` blocks for Gradle Declarative (XDL).

### Apply the plugin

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

Check the README.md for more info
