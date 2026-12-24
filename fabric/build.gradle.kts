import net.thebrokenscript.gradle.DiscordPublish
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion

plugins {
    id("tbs-publish")
    id("tbs-fabric")
    id("shadow-parent")
}

base.archivesName = "brokencore-fabric"

loom {
    accessWidenerPath = file("src/main/resources/brokencore.accesswidener")
}

loom.runs.configureEach {
    generateRunConfig.set(true)
    displayName.set("Fabric - $name")
}

kotlin.compilerOptions.optIn.add("net.thebrokenscript.brokencore.impl.BrokenCoreInternal")

val portingLib = "3.1.0-beta.90+1.21.1"

val portingLibBundled = listOf(
    "base", "blocks", "client_events", "common", "config", "core",
    "entity", "fluids", "gametest", "gui_utils", "item_abilities",
    "level_events", "loot", "mixin_extensions", "registry",
    "resources", "tags", "transfer",
)

val kotlinVersion = getKotlinPluginVersion()

dependencies {
    api(rootProject)
    val kotlinLibs = listOf(
        kotlin("stdlib", kotlinVersion),
        kotlin("stdlib-jdk7", kotlinVersion),
        kotlin("stdlib-jdk8", kotlinVersion),
        kotlin("reflect", kotlinVersion),

        "org.jetbrains.kotlinx:kotlinx-serialization-core-jvm:${"kotlin_serialization"()}",
        "org.jetbrains.kotlinx:kotlinx-serialization-json-jvm:${"kotlin_serialization"()}",

        "org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:${"kotlin_coroutines"()}",
        "org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:${"kotlin_coroutines"()}",
        "net.shadowmaster435:parsinator-jvm:2.2.1",
        "io.github.wasabithumb:jtoml:1.8.3",
    )

    for (lib in kotlinLibs) {
        api(lib)
        include(lib)
    }

    include(modApi("software.bernie.geckolib:geckolib-fabric-${"minecraft_version"()}:${"geckolib_version"()}")!!)

    modApi("io.github.fabricators_of_create.Porting-Lib:gametest:$portingLib")
    for (module in listOf("base", "client_events", "entity")) {
        modApi("io.github.fabricators_of_create.Porting-Lib:$module:$portingLib") {
            exclude(group = "io.github.fabricators_of_create.Porting-Lib", module = "gametest")
        }
    }
    for (module in portingLibBundled) {
        include("io.github.fabricators_of_create.Porting-Lib:$module:$portingLib")
    }

    include(modApi("fuzs.forgeconfigapiport:forgeconfigapiport-fabric:21.1.4")!!)
    include(modApi("fuzs.extensibleenums:extensibleenums-fabric:21.1.1")!!)
    include(modApi("io.wispforest:owo-lib:${"owo_fabric_version"()}")!!)
    include(modApi("dev.ryanhcode.sable-companion:sable-companion-fabric-${"minecraft_version"()}:${"sable_companion_version"()}")!!)
    include(modApi("com.zigythebird.playeranim:PlayerAnimationLibFabric:${"pal_version"()}")!!)

    for (lib in listOf(
        "io.github.llamalad7:mixinextras-fabric:0.5.3",
        "com.github.bawnorton.mixinsquared:mixinsquared-fabric:0.3.3",
    )) {
        api(lib)
        annotationProcessor(lib)
        include(lib)
    }

    modCompileOnly("com.terraformersmc:modmenu:${"modmenu_version"()}")
    modLocalRuntime("com.terraformersmc:modmenu:${"modmenu_version"()}")
}

tasks.register<DiscordPublish>("publishDiscord") {
    group = "publishing"
    customName = "BrokenCore (Fabric)"

    val publishTask =
        tasks.getByName<PublishToMavenRepository>("publishMavenJavaPublicationToTheBrokenScriptRepository")
    val repoUrl = publishTask.repository.url

    val group = project.group.toString().replace(".", "/")
    val artifact = project.base.archivesName.get()
    val projVersion = project.version.toString()

    jarUrl = "$repoUrl$group/$artifact/$projVersion/${artifact}-${project.version}.jar"
    version = projVersion
    javadocUrl =
        "${repoUrl.let { "${it.scheme}://${it.host}/docs/javadoc${it.path}$group/$artifact/$projVersion/" }}raw/index.html"

    dependsOn(publishTask)
}

operator fun String.invoke() = prop(this)
