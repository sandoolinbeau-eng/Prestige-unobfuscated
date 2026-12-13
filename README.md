# Prestige (unobfuscated / decompiled source)

Reconstruction of the Java source for the `Prestige` Fabric mod from
`Prestige-Mod-Injector-universal-patched.jar`.

## Layout

- `src/main/java/dev/zprestige/modinjector/PrestigeModInjector.java`
  - client entrypoint (`onInitializeClient`): extracts the bundled native
    DLLs (bootstrap, VC runtime DLLs, optional Virtualizer SDK) from the
    mod jar into a temp dir, registers a shutdown-hook cleanup, then loads
    `PrestigeModBootstrap.dll` via `System.load`.
- `src/main/java/dev/zprestige/modinjector/PrestigeSupportLoader.java`
  - pre-launch entrypoint: on Windows amd64/x86_64, copies
    `PrestigeSupport.dll` out of the jar to a temp dir and loads it.
- `src/main/resources/native/windows-x86-64/` — the native DLLs (Windows only).
- `src/main/resources/fabric.mod.json` — mod metadata (id `prestige`).

## Build

```
./gradlew build
```

Or compile the Java sources directly with `javac` (against fabric-loader
on the classpath); the native DLLs are Windows-only and are copied into
the jar's `native/windows-x86-64/` folder.

## Usage (original mod)

The mod is self-contained: drop the mod jar into the `mods` folder of a
Fabric client. The preLaunch entrypoint loads the support DLL; the client
entrypoint extracts the bootstrap and dependencies and loads the
virtualizer. Alternatively use the bundled `Prestige Launcher.exe`
(launch-time injection).

Note: the native DLLs (`*.dll`) are Windows binaries and cannot be
rebuilt from Java source.
