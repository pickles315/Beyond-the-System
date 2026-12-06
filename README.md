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
.gradlew.bat build
```

Run the Minecraft client development environment:

```powershell
.gradlew.bat runClient
```

The built mod JAR will be in `build/libs/`.

## Roadmap

See [ROADMAP.md](ROADMAP.md) for the project plan and design requirements.

## Project status

Phase 1 — Project Setup.

## Automated builds and releases

Every push to `main` and every pull request targeting `main` runs the build workflow. The compiled JAR is uploaded as a workflow artifact.

To publish a versioned GitHub Release, create and push a version tag, for example:

```powershell
git tag v0.1.0
git push origin v0.1.0
```

The release workflow builds using the tag as the mod version and attaches the resulting JAR to the GitHub Release.
