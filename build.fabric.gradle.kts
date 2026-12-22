import net.fabricmc.loom.api.LoomGradleExtensionAPI
import org.gradle.kotlin.dsl.the

plugins {
    id("net.fabricmc.fabric-loom") apply false
    id("dev.isxander.mtk.accessx")
    id("dev.isxander.mtk.manifests")
    id("dev.isxander.mtk.modrepos")
    id("me.modmuss50.mod-publish-plugin")
    `maven-publish`
}

fun prop(key: String): String = sc.properties.get<String>(key)

val deobfuscated = sc.current.parsed >= "26.1"

if (deobfuscated) {
    apply(plugin = "net.fabricmc.fabric-loom")
} else {
    apply(plugin = "net.fabricmc.fabric-loom-remap")
}

val loom = the<LoomGradleExtensionAPI>()

version = "${prop("mod.version")}+${sc.current.version}"
base.archivesName.set("${prop("mod.id")}-fabric")

val requiredJava = if (sc.current.parsed >= "26.1") JavaVersion.VERSION_25 else JavaVersion.VERSION_21

repositories {
    minecraft()
    fabricMC()
    maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
    isxander()
}

val awSource = sc.process(rootProject.file("modstitch.accesswidener"), ".accessx/accesswidener")

val fabricAw = accessx.convert("fabricAw", sourceSets.main.get()) {
    inputFiles.from(awSource)
    outputFormat.set(accessx.AW_V1)
}

loom.accessWidenerPath.set(awSource)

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

val embeddedJarPath = "libs/mixinextras-fabric-${prop("deps.mixinextras")}.jar"

val common = manifests.manifest {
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

val fabricManifestTask = manifests.fabricModJson(sourceSets.main.get()) {
    from(common)

    entrypoint("main", "io.github.akashiikun.mavapi.impl.MavApiInit::onInitialize")

    accessWidener(fabricAw)

    dependency {
        modId.set("fabric-api")
        versionRange(prop("deps.fabric_api"))
        depends()
    }

    customData.put("modmenu", mapOf("badges" to listOf("library")))

    jars.set(listOf(embeddedJarPath))
}

fabricManifestTask.configure {
    doLast {
        val file = outputFile.get().asFile
        val json = com.google.gson.JsonParser.parseString(file.readText()).getAsJsonObject()

        if (!json.has("jars")) {
            val array = com.google.gson.JsonArray()
            spec.get().jars.get().forEach {
                val entry = com.google.gson.JsonObject()
                entry.addProperty("file", it)
                array.add(entry)
            }
            json.add("jars", array)
            file.writeText(com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(json))
        }
    }
}

val jarInJar = configurations.create("jarInJar")

val modImplementation = if (deobfuscated) "implementation" else "modImplementation"

dependencies {
    "minecraft"("com.mojang:minecraft:${sc.current.version}")

    if (!deobfuscated) {
        "mappings"(loom.officialMojangMappings())
    }

    add(modImplementation, "net.fabricmc:fabric-loader:${prop("deps.fabric_loader")}")
    add(modImplementation, "net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric_api")}")

    jarInJar("io.github.llamalad7:mixinextras-fabric:${prop("deps.mixinextras")}")
}

val copyJiJ = tasks.register<Copy>("copyJiJ") {
    from(jarInJar)
    into(layout.buildDirectory.dir("jars"))
}

tasks.processResources {
    dependsOn(copyJiJ)
    from(copyJiJ) { into("libs") }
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
    displayName.set("${prop("mod.version")} (${sc.current.version} Fabric)")
    changelog.set(if (changelogFile.exists()) changelogFile.readText() else "")
    type.set(
        when {
            "alpha" in prop("mod.version") -> ALPHA
            "beta" in prop("mod.version") -> BETA
            else -> STABLE
        }
    )
    modLoaders.add("fabric")
    dryRun.set(cfToken == null && mrToken == null && prop("runDry").toBoolean())

    if (cfId.isNotBlank() && cfToken != null) {
        curseforge {
            projectId.set(cfId)
            accessToken.set(cfToken)
            minecraftVersionList(prop("mod.mc_releases"))
            client.set(true)
            server.set(true)
            announcementTitle.set("Download ${sc.current.version} for Fabric from CurseForge")
            requires("fabric-api")
        }
    }

    if (mrId.isNotBlank() && mrToken != null) {
        modrinth {
            projectId.set(mrId)
            accessToken.set(mrToken)
            minecraftVersionList(prop("mod.mc_releases"))
            announcementTitle.set("Download ${sc.current.version} for Fabric from Modrinth")
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            groupId = "io.github.akashiikun"
            artifactId = "mavapi"
            this.version ="${project.version}-fabric"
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