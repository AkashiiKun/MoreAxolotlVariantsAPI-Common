
pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
        // Neo Loom is published here, not on the plugin portal.
        maven("https://repo.codemc.io/repository/relativitymc/") { name = "RelativityMC" }
    }

    plugins {
        // Both loom variants: the remap alias for obfuscated Minecraft, the no-remap marker for
        // 1.21.11+. The version projects pick one at apply time (see build.<loader>.gradle.kts).
        id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
        id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT"
        id("org.relativitymc.neo-loom") version "1.19-SNAPSHOT"
        id("org.relativitymc.neo-loom-remap") version "1.19-SNAPSHOT"
        id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"

        // modstitch-toolkit (https://github.com/isXander/modstitch-toolkit)
        id("dev.isxander.mtk.accessx") version "0.1.1"
        id("dev.isxander.mtk.manifests") version "0.1.5"
        id("dev.isxander.mtk.commonconf") version "0.1.1"
        id("dev.isxander.mtk.modrepos") version "0.1.2"

        // mod-publish-plugin (https://github.com/modmuss50/mod-publish-plugin)
        id("me.modmuss50.mod-publish-plugin") version "2.2.1"
    }
}

plugins {
    // https://stonecutter.kikugie.dev/blog/changes/0.9
    id("dev.kikugie.stonecutter") version "0.9.8"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Each version project gets its own build script per loader: build.<loader>.gradle.kts
        fun match(project: String, vararg loaders: String, version: String = project) {
            for (loader in loaders) version("$project-$loader", version).buildscript("build.$loader.gradle.kts")
        }

        match("1.21.1", "fabric", "neoforge")
        match("1.21.11", "fabric", "neoforge")
        match("26.1.2", "fabric", "neoforge")
        match("26.2", "fabric", "neoforge")
        match("26.3", "fabric", "neoforge")
        match("26.4", "fabric", "neoforge")
        match("26.4.1", "fabric", "neoforge")

        vcsVersion = "1.21.11-fabric"
    }
}

rootProject.name = "More Axolotl Variants API"
