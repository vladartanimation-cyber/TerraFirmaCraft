import groovy.json.JsonOutput
import groovy.json.JsonSlurper

plugins {
    id("net.neoforged.moddev") version "2.0.151"
    id("net.neoforged.licenser") version "0.7.5"
}


// Toolchain versions
val minecraftVersion: String = "26.4.1"
val neoForgeVersion: String = "26.4.1.5-beta"

// Dependency versions
val emiFileId: String = "10597720"
val jeiVersion: String = "32.5.0.18"
val patchouliVersion: String = "26.4.1-95-port1-SNAPSHOT"

val modId: String = "tfc"
val modVersion: String = System.getenv("VERSION") ?: "0.0.0-indev"
val modJavaVersion: String = "25"
val modIsInCI: Boolean = !modVersion.contains("-indev")
val modDataOutput: String = "src/generated/resources"


val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val modReplacementProperties = mapOf(
        "modId" to modId,
        "modVersion" to modVersion,
        "minecraftVersionRange" to "[$minecraftVersion]",
        "neoForgeVersionRange" to "[$neoForgeVersion,)",
        "patchouliVersionRange" to "[$patchouliVersion,)",
        "jeiVersionRange" to "[$jeiVersion,)"
    )
    inputs.properties(modReplacementProperties)
    expand(modReplacementProperties)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}

neoForge {
    version = neoForgeVersion // this is here because declaring a neoForge version enables 'additionalRuntimeClasspath'
}

mixin {
    // Generate the production reference map required by tfc.mixins.json.
    add(sourceSets.main.get(), "tfc.refmap.json")
    config("tfc.mixins.json")
}

base {
    archivesName.set("TerraFirmaCraft-NeoForge-$minecraftVersion")
    group = "net.dries007.tfc"
    version = modVersion
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(modJavaVersion))
}

repositories {
    mavenCentral()
    maven("https://maven.neoforged.net/releases")
    maven("https://repo.spongepowered.org/repository/maven-public/")
    mavenLocal()
    exclusiveContent {
        forRepository { maven("https://maven.terraformersmc.com/") }
        filter { includeGroup("dev.emi") }
    }
    exclusiveContent {
        forRepository { maven("https://maven.blamejared.com/") }
        filter { includeGroup("mezz.jei") }
    }
    exclusiveContent {
        forRepository { maven("https://maven.k-4u.nl/") }
        filter { includeGroup("mcjty.theoneprobe") }
    }
    maven("https://maven.blamejared.com") // Also allow mavenLocal() to resolve the CI-published ported Patchouli artifacts.
    exclusiveContent {
        forRepository { maven("https://www.cursemaven.com") }
        filter { includeGroup("curse.maven") }
    }
}

sourceSets {
    main {
        resources {
            srcDir(modDataOutput)
            srcDir(generateModMetadata)
        }
    }
    create("data")
    create("gameTest") {
        compileClasspath += sourceSets.main.get().output
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
}

neoForge {
    addModdingDependenciesTo(sourceSets["data"])
    addModdingDependenciesTo(sourceSets["gameTest"])
    validateAccessTransformers = true

    // Declare mods before runs so individual runs can choose their exact mod set.
    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets["data"])
        }

        create("tfc_gametests") {
            sourceSet(sourceSets["gameTest"])
        }
    }

    runs {
        configureEach {
            // Only JBR allows enhanced class redefinition, so ignore the option for any other JDKs
            jvmArguments.addAll("-XX:+IgnoreUnrecognizedVMOptions", "-XX:+AllowEnhancedClassRedefinition", "-ea")
            systemProperty("tfc.enableDebugSelfTests", "true")
        }
        register("client") {
            client()
            gameDirectory = file("run/client")
        }
        register("server") {
            server()
            gameDirectory = file("run/server")
            programArgument("--nogui")
        }
        register("data") {
            serverData()
            sourceSet = sourceSets["data"]
            loadedMods = listOf(mods[modId])
            programArguments.addAll("--all", "--mod", modId, "--output", file(modDataOutput).absolutePath, "--existing", file("src/main/resources").absolutePath, "--existing", file(modDataOutput).absolutePath)
        }

        register("gameTestServer") {
            type = "gameTestServer"
            gameDirectory = file("run/gameTestServer")
            systemProperty("neoforge.enabledGameTestNamespaces", "tfc_gametests")
        }
    }

    unitTest {
        enable()
        testedMod = mods[modId];
    }

    ideSyncTask(generateModMetadata)
}

dependencies {
    // Generate the refmap used by TFC's runtime Mixin configuration.
    annotationProcessor("org.spongepowered:mixin:0.8.7:processor")

    // Used by Helpers.uncheck for unchecked functional exception handling.
    implementation("com.machinezoo.noexception:noexception:1.9.1")

    // EMI
    compileOnly(group = "curse.maven", name = "pf-emi-1654612", version = emiFileId)
    //runtimeOnly("dev.emi:emi-neoforge:${emiVersion}")

    // JEI
    compileOnly("mezz.jei:jei-${minecraftVersion}-common-api:${jeiVersion}")
    compileOnly("mezz.jei:jei-${minecraftVersion}-neoforge-api:${jeiVersion}")
    runtimeOnly("mezz.jei:jei-${minecraftVersion}-neoforge:${jeiVersion}")

    // Patchouli
    // We need to compile against the full JAR, not just the API, because we do some egregious hacks.
    implementation("vazkii.patchouli:patchouli-neoforge:$patchouliVersion")
    "dataImplementation"("vazkii.patchouli:patchouli-xplat:$patchouliVersion")
    // The isolated data run loads TFC as a mod and must therefore see its required Patchouli mod at runtime.
    "dataRuntimeOnly"("vazkii.patchouli:patchouli-neoforge:$patchouliVersion")
    "dataRuntimeOnly"("com.machinezoo.noexception:noexception:1.9.1")

    // Jade / The One Probe
    implementation(group = "curse.maven", name = "jade-324717", version = "10398159")
    compileOnly(group = "curse.maven", name = "the-one-probe-245211", version = "10496144")

    // ModernFix is intentionally omitted: the available dev dependency is for older Minecraft versions.

    // Sodium - useful for testing graphics behavior
//    runtimeOnly(group = "curse.maven", name = "sodium-394468", version = "6382651")

    // Data
    "dataImplementation"(sourceSets["main"].output)

    // Test
    // Use JUnit at runtime, plus depend on data to allow us to mock certain data without having to load a server
    testImplementation(sourceSets["data"].output)
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.3")

    // In-game tests are kept in a separate mod source set and are never packaged in the TFC JAR.
    add("gameTestImplementation", sourceSets.main.get().output)
    add("gameTestImplementation", "net.neoforged:testframework:$neoForgeVersion")
}

// Automatically apply a license header when running checkLicense / updateLicense
license {
    header(project.file("HEADER.txt"))

    include("**/*.java")
    exclude("net/dries007/tfc/world/noise/FastNoiseLite.java") // Fast Noise
    exclude("net/dries007/tfc/client/model/ContainedFluidModel.java") // Adapted from NeoForge; retains LGPL-2.1-only license
}

abstract class MinifyJsonTask : DefaultTask() {

    @get:InputDirectory
    abstract val dir: DirectoryProperty

    @TaskAction
    fun minify() {
        val jsonSlurper = JsonSlurper()
        var jsonMinified = 0
        var jsonBytesBefore = 0L
        var jsonBytesAfter = 0L
        val start = System.currentTimeMillis()

        dir.get().asFileTree.matching {
            include("**/*.json")
        }.forEach { file ->
            jsonMinified++
            jsonBytesBefore += file.length()
            try {
                val parsed = jsonSlurper.parse(file)
                val minified = JsonOutput.toJson(parsed)
                    .replace("\"__comment__\":\"This file was automatically created by mcresources\",", "")
                file.writeText(minified)
            } catch (e: Exception) {
                logger.error("JSON Error in ${file.path}", e)
                throw e
            }
            jsonBytesAfter += file.length()
        }

        logger.lifecycle(
            "Minified $jsonMinified JSON files. Reduced ${jsonBytesBefore / 1024} kB → ${(jsonBytesAfter / 1024)} kB. Took ${System.currentTimeMillis() - start} ms"
        )
    }
}

if (modIsInCI) {
    tasks.register<MinifyJsonTask>("minifyJson") {
        // `processResources` writes into build/resources/main
        dir.set(layout.buildDirectory.dir("resources/main"))
    }

    tasks.named<ProcessResources>("processResources") {
        finalizedBy("minifyJson") // run AFTER processResources
    }
}


tasks {
    test {
        useJUnitPlatform()
        testLogging {
            events("failed", "standardError")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            showCauses = true
            showExceptions = true
            showStackTraces = true
        }
    }

    jar {
        manifest {
            attributes["Implementation-Version"] = project.version
        }
    }

    named("check") {
        dependsOn("compileGameTestJava")
    }

    named("neoForgeIdeSync") {
        dependsOn(generateModMetadata)
    }
}
