# Pulse Base Library

Shared base library for PulseOfEvents projects.

## Modules

- `core`: Android-safe JVM logic for pulse plugin packaging, installation, configuration parsing, placeholder resolution, JavaScript mapping, GitHub release discovery, and WebSocket access.
- `spring`: Spring Boot auto-configuration that exposes the `core` services as beans for the non-Android projects.

## What moved out of Android

The following Android app responsibilities now have a shared home in this repository:

- unpacking and validating `.pulse` plugin archives
- building plugin archives and `pulses_index.json`
- parsing `config.json`
- resolving `${PLACEHOLDER}` values
- executing `mapping.js` against incoming event JSON
- discovering downloadable pulse assets from GitHub releases
- opening WebSocket event streams

Android should keep only platform-specific concerns:

- `Context`, `Uri`, file picker, permissions
- foreground services and notifications
- secure credential storage
- audio playback and widget / wallpaper UI

## Spring usage

Add the `spring` module to JVM services and configure:

```yaml
pulse:
  base:
    storage-root: ./var/pulses
    github:
      owner: arkascha
      repository: PulseOfEvents
      user-agent: PulseBase-Service
```

This registers:

- `PulsePluginManager`
- `PulsePackageBuilder`
- `PulseConfigParser`
- `PlaceholderResolver`
- `GitHubPulseClient`
- `WebSocketPulseEventSource`

## Android submodule integration

Add this repository to the Android app as a git submodule and include the `core` module from Gradle.

```bash
git submodule add <repo-url> library/pulse-base
```

Then in the Android build:

```kotlin
include(":app")
include(":library:pulse-base:core")
project(":library:pulse-base:core").projectDir = file("library/pulse-base/core")
```

And depend on:

```kotlin
implementation(project(":library:pulse-base:core"))
```

## Recommended Android refactor

- Replace `PulseManager` with `PulsePluginManager`.
- Replace `ScriptEvaluator` with `JavascriptPulseMapper`.
- Replace `GitHubPulseService` with `GitHubPulseClient`.
- Keep `SecurityHelper`, audio playback, Room, services, and UI inside Android.
- Make Android services use `WebSocketPulseEventSource` and the parsed `PulsePluginDescriptor` instead of reading raw config values directly.
