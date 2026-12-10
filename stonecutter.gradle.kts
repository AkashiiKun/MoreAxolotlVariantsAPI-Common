plugins {
    // No `base`/`java` here: the stonecutter root must not be a buildable project.
    id("dev.kikugie.stonecutter")

    // No Loom here on purpose. Fabric Loom and Neo Loom share the class name
    // net.fabricmc.loom.LoomRemapGradlePlugin, so if both jars end up on one project's buildscript
    // classpath, Neo Loom's plugin descriptor resolves to Fabric Loom's class and plain Fabric Loom
    // is applied instead (which is why `forgeUserdev` was missing). Each version project gets its
    // own plugin through build.<loader>.gradle.kts, and the versions come from pluginManagement.
}

stonecutter active "1.21.11-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Version- and loader-specific values from stonecutter.properties.toml
    properties {
        tags(version, loader)
    }

    // Constants for the `//? if fabric` / `//? if neoforge` switches in the source
    constants {
        match(loader, "fabric", "neoforge")
    }

    replacements {
        // The source is written in the modern `Identifier` spelling, so the rewrite runs on the older
        // branch. `ModelIdentifier` becomes `ModelResourceLocation` under the same rule.
        string(current.parsed < "1.21.11") {
            replace("Identifier", "ResourceLocation")
        }

        string(current.parsed >= "1.21.11") {
            replace("import net.minecraft.Util;", "import net.minecraft.util.Util;")
        }

        string(current.parsed >= "26.1") {
            replace("FabricTrackedDataRegistry", "FabricEntityDataRegistry")
        }

        // Minecraft is deobfuscated from 26.1 on, so the access widener has no mappings namespace to
        // remap into and must use the official names. Must match the `deobfuscated` gate in
        // build.<loader>.gradle.kts, otherwise loom rejects the header.
        string(current.parsed >= "26.1") {
            replace("accessWidener v1 named", "accessWidener v1 official")
        }

        string(current.parsed >= "26.2") {
            replace("logoFile", "iconFile")
        }
    }
}

allprojects {
    repositories {
        mavenCentral()
    }
}

version = property("mod.version") as String
