import net.thebrokenscript.gradle.DiscordPublish

plugins {
    id("tbs-publish")
    id("tbs-neoforge")
    id("shadow-parent")

    id("org.sinytra.adapter.userdev") version "1.2.1-SNAPSHOT"
}

base.archivesName = "brokencore-neoforge"

neoForge {
    runs.configureEach {
        ideName = "NeoForge - $name"
    }
}

kotlin.compilerOptions.optIn.add("net.thebrokenscript.brokencore.impl.BrokenCoreInternal")

fun DependencyHandler.jijFix(name: String, verProp: String) {
    jarJar(additionalRuntimeClasspath(name) {
        version {
            strictly("${verProp}_range"())
            prefer(verProp())
        }
    })
}

dependencies {
    api(rootProject)

    "software.bernie.geckolib:geckolib-neoforge-${"minecraft_version"()}:${"geckolib_version"()}".let {
        api(it)
        jarJar(it)
    }

    "io.wispforest:owo-lib-neoforge:${"owo_version"()}".let {
        api(it)
        jarJar(it)
        accessTransformers(it)
        interfaceInjectionData(it)
    }

    "fuzs.extensibleenums:extensibleenums-neoforge:21.1.1".let {
        api(it)
        jarJar(it)
    }

    "com.zigythebird.playeranim:PlayerAnimationLibNeo:${"pal_version"()}".let {
        api(it) { isTransitive = false }
        jarJar(it) { isTransitive = false }
    }

    for (lib in listOf(
        "io.github.llamalad7:mixinextras-neoforge:0.5.3",
        "com.github.bawnorton.mixinsquared:mixinsquared-neoforge:0.3.3",
    )) {
        api(lib)
        annotationProcessor(lib)
        jarJar(lib)
    }

    "io.github.wasabithumb:jtoml:1.8.3".let {
        api(it)
        jarJar(it)
    }

    for (lib in listOf(
        "io.wispforest:endec:0.1.8",
        "io.wispforest.endec:gson:0.1.5",
        "io.wispforest.endec:netty:0.1.4",
    )) {
        implementation(lib) {
            exclude(group = "it.unimi.dsi")
            exclude(group = "com.google.guava")
            exclude(group = "com.google.code.gson")
            exclude(group = "io.netty")
        }
        jarJar(lib)
    }

    jarJar("org.jcodec:jcodec:[0.2.5,0.2.6)")
    additionalRuntimeClasspath(jarJar("net.shadowmaster435:parsinator-jvm:2.2.1") {
        isTransitive = false
    })
    api("net.shadowmaster435:parsinator-jvm:2.2.1")

    additionalRuntimeClasspath(jarJar(kotlin("stdlib"))!!)
    additionalRuntimeClasspath(jarJar(kotlin("stdlib-jdk7"))!!)
    additionalRuntimeClasspath(jarJar(kotlin("stdlib-jdk8"))!!)
    additionalRuntimeClasspath(jarJar(kotlin("reflect"))!!)
    jijFix("org.jetbrains.kotlinx:kotlinx-serialization-core", "kotlin_serialization")
    jijFix("org.jetbrains.kotlinx:kotlinx-serialization-core-jvm", "kotlin_serialization")
    jijFix("org.jetbrains.kotlinx:kotlinx-serialization-json", "kotlin_serialization")
    jijFix("org.jetbrains.kotlinx:kotlinx-serialization-json-jvm", "kotlin_serialization")

    jijFix("org.jetbrains.kotlinx:kotlinx-coroutines-core", "kotlin_coroutines")
    jijFix("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm", "kotlin_coroutines")
    jijFix("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8", "kotlin_coroutines")

    additionalRuntimeClasspath(jarJar("com.github.Elenterius.Fabiko:core:c23bda9bb9") {
        isTransitive = false
    })

    "dev.ryanhcode.sable-companion:sable-companion-common-${"minecraft_version"()}:${"sable_companion_version"()}".let {
        compileOnly(it)

        jarJar(it) {
            version {
                strictly("[${"sable_companion_version"()},)")
                prefer("sable_companion_version"())
            }
        }
    }

    compileOnly("foundry.veil:veil-neoforge-${"minecraft_version"()}:${"veil_version"()}")
}

tasks.register<DiscordPublish>("publishDiscord") {
    group = "publishing"
    customName = "BrokenCore (NeoForge)"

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
