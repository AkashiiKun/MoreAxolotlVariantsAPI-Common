import dev.isxander.mtk.manifests.spec.NeoForgeModsTomlSpec
import dev.isxander.mtk.manifests.task.ManifestGenerateTask
import net.fabricmc.loom.api.LoomGradleExtensionAPI
import org.gradle.kotlin.dsl.the
import tools.jackson.core.util.DefaultIndenter
import tools.jackson.core.util.DefaultPrettyPrinter
import tools.jackson.databind.JsonNode
import tools.jackson.databind.node.JsonNodeFactory
import tools.jackson.databind.node.ObjectNode
import tools.jackson.dataformat.toml.TomlMapper
import java.nio.charset.StandardCharsets

plugins {
    id("org.relativitymc.neo-loom") apply false
    id("dev.isxander.mtk.accessx")
    id("dev.isxander.mtk.manifests")
    id("dev.isxander.mtk.modrepos")
    id("me.modmuss50.mod-publish-plugin")
    `maven-publish`
}

fun prop(key: String): String = sc.properties.get<String>(key)

val deobfuscated = sc.current.parsed >= "26.1"

if (deobfuscated) {
    apply(plugin = "org.relativitymc.neo-loom")
} else {
    apply(plugin = "org.relativitymc.neo-loom-remap")
}

val loom = the<LoomGradleExtensionAPI>()

version = "${prop("mod.version")}+${sc.current.version}"
base.archivesName.set("${prop("mod.id")}-neoforge")

val requiredJava = if (sc.current.parsed >= "26.1") JavaVersion.VERSION_25 else JavaVersion.VERSION_21

repositories {
    minecraft()
    neoForged()
    isxander()
}

val awSource = sc.process(rootProject.file("modstitch.accesswidener"), ".accessx/accesswidener")

val neoforgeAt = accessx.convert("neoforgeAt") {
    inputFiles.from(awSource)
    outputFormat.set(accessx.AT)
}

dependencies {
    "minecraft"("com.mojang:minecraft:${sc.current.version}")

    if (!deobfuscated) {
        "mappings"(loom.officialMojangMappings())
    }

    "forgeUserdev"("net.neoforged:neoforge:${prop("deps.neo_loader")}:userdev")

    "implementation"("io.github.llamalad7:mixinextras-neoforge:${prop("deps.mixinextras")}")
}

loom.runs.all {
    runDirectory.set(rootProject.file("run"))
}

val testmod = sourceSets.create("testmod") {
    compileClasspath += sourceSets.main.get().compileClasspath
    runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

loom.mods {
    register("mavapi-test") { sourceSet(testmod) }
}

loom.runs {
    register("testmodClient") {
        client()
        sourceSet.set(testmod.name)
        runDirectory.set(rootProject.file("run"))
    }
}

manifests {
    val common = manifest {
        modId.set(prop("mod.id"))
        version.set(project.version.toString())
        displayName.set(prop("mod.name"))
        description.set(prop("mod.description"))
        authors.set(listOf(prop("mod.author")))
        licenses.set(listOf(prop("mod.license")))
        homepage.set("https://github.com/${prop("mod.github")}")
        sourcesUrl.set("https://github.com/${prop("mod.github")}")
        issueTrackerUrl.set("https://github.com/${prop("mod.github")}/issues")
        iconPath.set("icon.png")

        dependency {
            modId.set("minecraft")
            versionRange(prop("mod.mc_compat"))
            required()
        }

        mixin("${prop("mod.id")}.mixins.json")
    }

    neoForgeModsToml(sourceSets.main.get()) {
        from(common)

        modLoader.set("javafml")
        loaderVersion.set("[1,)")

        if (sc.current.parsed >= "1.21.6") {
            mixin("${prop("mod.id")}-neoforge.mixins.json")
        }

        accessTransformer(neoforgeAt)

        dependency {
            modId.set("neoforge")
            versionRange("[${prop("deps.neo_loader")},)")
            required()
        }
    }
}

// https://github.com/isXander/modstitch-toolkit/blob/01dbb89a28131375eb2c514585b055cfd62c414d/modstitch-manifests/src/main/kotlin/dev/isxander/mtk/manifests/gen/NeoForgeModsTomlGenerator.kt#L6
tasks.withType(ManifestGenerateTask::class).all {
    doLast {
        val tomlMapper = TomlMapper.builder().defaultPrettyPrinter(
            DefaultPrettyPrinter()
                .withArrayIndenter(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE)).build();
        val toml = tomlMapper.readTree(outputFile.asFile.get().readText(StandardCharsets.UTF_8))
        val list : JsonNode? = toml.get("mods")
        var found = false
        list?.forEach { it ->
            val spec = spec.get() as NeoForgeModsTomlSpec
            if (it.get("modId").isString && it.get("modId").stringValue() == spec.modId.get()) {
                (it as ObjectNode)["iconFile"] = JsonNodeFactory.instance.stringNode(spec.logoFile.get())
                found = true
                return@forEach
            }
        }
        if (found) {
            outputFile.asFile.get().writeText(tomlMapper.writeValueAsString(toml))
        }
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

val modJarFiles = if (deobfuscated) {
    (tasks.named("jar") as TaskProvider<Jar>).flatMap { it.archiveFile }
} else {
    (tasks.named("remapJar") as TaskProvider<net.fabricmc.loom.task.RemapJarTask>).flatMap { it.archiveFile }
}
val modSourcesJarFiles = if (deobfuscated) {
    (tasks.named("sourcesJar") as TaskProvider<Jar>).flatMap { it.archiveFile }
} else {
    (tasks.named("remapSourcesJar") as TaskProvider<net.fabricmc.loom.task.RemapSourcesJarTask>).flatMap { it.archiveFile }
}

fun optProp(key: String): String = findProperty(key)?.toString() ?: ""

val cfToken = optProp("curseforge.token")
val mrToken = optProp("modrinth.token")
val cfId = optProp("pub.curseforge.id")
val mrId = optProp("pub.modrinth.id")
val changelogFile = rootProject.file("changelog.md")

publishMods {
    file.set(modJarFiles)
    displayName.set("${prop("mod.version")} (${sc.current.version} NeoForge)")
    changelog.set(if (changelogFile.exists()) changelogFile.readText() else "")
    type.set(when {
        "alpha" in prop("mod.version") -> ALPHA
        "beta" in prop("mod.version") -> BETA
        else -> STABLE
    })
    modLoaders.add("neoforge")
    dryRun.set(cfToken == null && mrToken == null && prop("runDry").toBoolean())

    if (cfId.isNotBlank() && cfToken != null) {
        curseforge {
            projectId.set(cfId)
            accessToken.set(cfToken)
            minecraftVersionList(prop("mod.mc_releases"))
            client.set(true)
            server.set(true)
            announcementTitle.set("Download ${sc.current.version} for NeoForge from CurseForge")
            requires("neoforge")
        }
    }

    if (mrId.isNotBlank() && mrToken != null) {
        modrinth {
            projectId.set(mrId)
            accessToken.set(mrToken)
            minecraftVersionList(prop("mod.mc_releases"))
            announcementTitle.set("Download ${sc.current.version} for NeoForge from Modrinth")
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            groupId = "io.github.akashiikun"
            artifactId = "mavapi"
            version ="${project.version}-neoforge"
        }
    }
}

tasks {
    withType<Jar> {
        from(rootProject.file("LICENSE")) { rename("LICENSE", "LICENSE-" + prop("mod.id")) }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds the mod jar and copies the result to build/libs/{mod version}/"

        dependsOn("jar")
        from(jar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${prop("mod.version")}"))
    }
}
