# Beyond the System

A slow-burn psychological horror mod for Minecraft Java Edition 1.21.1.

## Project targets

- Minecraft: Java Edition 1.21.1
- Mod loader: NeoForge
- Java: 21
- Build system: Gradle with ModDevGradle
- Mod ID: `beyondthesystem`

## Development

Open this repository as a Gradle project in IntelliJ IDEA or VS Code.

Requirements:
- JDK 21
- Git

Build the mod:

```powershell
./gradlew.bat build
```

Run the Minecraft client development environment:

```powershell
./gradlew.bat runClient
```

The built mod JAR will be in `build/libs/`.

## Roadmap and current status

See [ROADMAP.md](ROADMAP.md) for the living development roadmap and [PHASE_5_PROGRESS.md](PHASE_5_PROGRESS.md) for current advanced-event implementation details.

Phases 1–5 have implementation in the repository. Phase 6 (external integration) is next. CI builds verify compilation; in-game testing is still required before behavior is considered fully verified.

## Automated builds and releases

Every push to `main` and every pull request targeting `main` runs the build workflow. The compiled JAR is uploaded as a workflow artifact.

The main-branch release workflow also publishes an automatic prerelease for each push. These are development/test builds, not stable releases.

For a manually versioned release, create and push a version tag only when intentionally preparing that release:

```powershell
git tag v0.1.0
git push origin v0.1.0
```
