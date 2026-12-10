<center>

![Logo](https://github.com/AkashiiKun/MoreAxolotlVariantsAPI-Common/blob/master/img/title.png?raw=true)

[![](https://media.discordapp.net/attachments/895334913560178698/1118530263329288362/wiki.png)](https://github.com/AkashiiKun/MoreAxolotlVariantsAPI-Common/wiki)
[![](https://cdn.discordapp.com/attachments/895334913560178698/915683102192468018/JoinDiscord.png)](https://discord.gg/7BSqZa9r3P)
[![](https://media.discordapp.net/attachments/895334913560178698/915683907649822750/reportissue.png)](https://github.com/AkashiiKun/MoreAxolotlVariantsAPI-Common/issues)

[![Modrinth](https://img.shields.io/modrinth/dt/t4Ybtys2?logo=modrinth&style=for-the-badge)](https://modrinth.com/mod/mavapi)
[![Modrinth](https://img.shields.io/modrinth/game-versions/t4Ybtys2?logo=modrinth&style=for-the-badge)](https://modrinth.com/mod/mavapi)

[![Downloads](http://cf.way2muchnoise.eu/full_709964_downloads.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/mavapi)
[![Versions](http://cf.way2muchnoise.eu/versions/709964.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/mavapi)

</center>

&nbsp;

# **Wiki**
Please take a look at the [Wiki](https://github.com/AkashiiKun/MoreAxolotlVariantsAPI-Common/wiki) page to get more information.

---

# Build toolchain

- **Gradle** 9.8.0 (wrapper), **Stonecutter** 0.9.8, **modstitch-toolkit** (`accessx` 0.1.1, `manifests` 0.1.5, `modrepos` 0.1.2), **foojay-resolver** 1.0.0.
- **Loom**: Fabric Loom 1.18-SNAPSHOT on the Fabric projects, [Neo Loom](https://github.com/RelativityMC/neo-loom) 1.18.5 (RelativityMC, from `https://repo.codemc.io/repository/relativitymc/`) on the NeoForge projects instead of ModDevGradle.
- **Versions**: `1.21.1`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, each built for both loaders (10 projects). Each version project uses `build.<loader>.gradle.kts`.
- **Java**: the mod toolchain is Java 21 below 26.1 and Java 25 from 26.1. The **Gradle process itself must run on Java 25** regardless — the modstitch plugins and `fabric-loom` 1.18-SNAPSHOT require JVM 25 in the buildscript, even for `:1.21.1-fabric`.

## Obfuscated vs deobfuscated

Minecraft is obfuscated up to 1.21.11 and deobfuscated from 26.1 on — the Fabric meta API publishes `intermediary` for 1.21.10 and 1.21.11 but reports `intermediary:0.0.0` from 26.1 — so:

- **Mappings** are only applied for `sc.current.parsed < "26.1"`. `officialMojangMappings()` throws in a deobfuscated environment, and 26.x has no mappings to apply.
- **The plugin variant matters.** `net.fabricmc.fabric-loom` and `org.relativitymc.neo-loom` are the *no-remap markers*; `...-loom-remap` are aliases for the remapping main plugin. Loom only turns off mappings and the `mod*` configurations when the marker id is the one actually applied (`LoomGradleExtensionImpl` checks `hasPlugin(LoomNoRemapGradlePlugin.NAME)`), so the choice is made per version project in the script body and cannot live in the `plugins {}` block.
- **Access widener namespace**: `named` for obfuscated versions (loom remaps the header), `official` for deobfuscated ones — see the replacement in `stonecutter.gradle.kts`.
- The two loom jars share the class name `net.fabricmc.loom.LoomRemapGradlePlugin`, so they must not end up on the same project's buildscript classpath; the root script deliberately does not declare loom `apply false`.

## Known gaps

- `modstitch-manifests` 0.1.5 (the latest release) has `jars` on the fabric.mod.json spec but its generator never writes it. Fabric only loads an embedded jar when the manifest lists it, so the field is patched onto the generated file by a `doLast` in `build.fabric.gradle.kts`. The spec models it as `ListProperty<String>`, while `V1ModMetadataParser.readNestedJarEntries` rejects a bare string (`Invalid type for JAR entry!`) and requires an object with a mandatory `file` key — the patch writes that object form. Other keys in the entry are only a parse warning, so nothing else is added.
- The manifest DSL has no `java` field, so the old template's `"java": ">=17"` cannot be expressed.
- `modstitch-commonconf` is not used: it only configures `net.fabricmc.fabric-loom` or `net.neoforged.moddev`, so it never fires for this setup.
- `mavapi-neoforge.mixins.json` is only listed in `neoforge.mods.toml` for `>=1.21.6`: its sole mixin,
  `CommonHooksMixin`, is gated `neoforge && >=1.21.6` in the source (NeoForge's
  `CommonHooks#verifyEntityDataAccessorRegistration` does not exist before then), so listing it on 1.21.1
  makes mixin fail at prepare time with `The specified mixin ... was not found`. The file is still packaged
  on 1.21.1 but nothing references it.
- No mixin annotation processor is configured, so the `refmap` both configs declare is never generated.
  That is fine in a dev run (loom and NeoForge remap at runtime), but a production NeoForge jar needs it.
- Mixin **targets** are not validated at build time: neither Loom nor Neo Loom checks that a `@Mixin` target
  class or method exists on the version being built. A clean compile only proves the mixin class itself
  compiles, so a target that exists on some versions and not others fails at runtime, not at build. The
  `//? if` gates in the source are the only protection.
- modstitch-toolkit has no jar-in-jar module. Fabric embeds mixinextras by hand (`jarInJar` configuration + `copyJiJ` + the `jars` field); NeoForge declares it as a plain dependency because Neo Loom has no `jarJar`.
- `modstitch-modrepos` 0.1.2 hardcodes `https://maven.kikuge.dev` (missing the `i`), which does not resolve; the correct `maven.kikugie.dev` is added by hand in the Fabric script.
- `src/testmod` is resources only (one datapack variant plus its textures). It is registered as its own
  source set and run configuration in both loader scripts, and is run with `runTestmodClient`.
- The stonecutter-processed access widener is written to `.accessx/` in each version project rather than
  `build/`: `sc.process` writes during configuration, so `clean` would delete it before the conversion
  task runs, and a task that re-runs `sc.process` cannot be used because its closure captures the script
  object, which the configuration cache rejects.

## Commands

```bash
./gradlew build                              # all four version projects
./gradlew :1.21.1-fabric:build             # one project
./gradlew :26.3-neoforge:build
./gradlew runClient                          # runs the active version; run/ at the root is shared
./gradlew :1.21.1-fabric:runTestmodClient    # the test mod loaded next to the main mod
./gradlew "Refresh active project"           # re-process the comments for the active version
```

Artifacts go to `versions/<version>-<loader>/build/libs/`, and `buildAndCollect` copies them to `build/libs/<mod version>/`.
