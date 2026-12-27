plugins {
    id("tbs-publish")
    id("tbs-minecraft")

    id("dev.yumi.gradle.licenser") version "4.0.+"
    kotlin("kapt")
}

base.archivesName = "brokencore-common"

license {
    rule(file("codeformat/HEADER"))

    include("src/**/*.kt")
    include("src/**/*.kts")
    include("src/**/*.java")

    include("neoforge/src/**/*.kt")
    include("neoforge/src/**/*.kts")
    include("neoforge/src/**/*.java")

    include("fabric/src/**/*.kt")
    include("fabric/src/**/*.kts")
    include("fabric/src/**/*.java")

    exclude("src/main/kotlin/compat/**/*.kt")
}

neoForge {
    accessTransformers.from(files("src/main/resources/META-INF/accesstransformer.cfg"))
}

kotlin.compilerOptions.optIn.add("net.thebrokenscript.brokencore.impl.BrokenCoreInternal")
kotlin.compilerOptions.freeCompilerArgs.add("-Xcompanion-blocks")

dependencies {
    api(kotlin("reflect"))

    compileOnlyApi("org.jetbrains.kotlinx:kotlinx-serialization-core:${"kotlin_serialization"()}")
    compileOnlyApi("org.jetbrains.kotlinx:kotlinx-serialization-json:${"kotlin_serialization"()}")

    compileOnlyApi("net.shadowmaster435:parsinator-jvm:2.2.1") { isTransitive = false }
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:${"kotlin_coroutines"()}")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:${"kotlin_coroutines"()}")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-jdk8:${"kotlin_coroutines"()}")

    compileOnly("fuzs.forgeconfigapiport:forgeconfigapiport-common-neoforgeapi:${"fcapi_version"()}")
    compileOnly("net.thebrokenscript:forgeconfigapiport-common:${"fcapi_version"()}")
    compileOnlyApi("fuzs.extensibleenums:extensibleenums-common:21.1.1")

    for (lib in listOf(
        "io.wispforest:endec:0.1.5.1",
        "io.wispforest.endec:gson:0.1.3.1",
        "io.wispforest.endec:netty:0.1.2",
    )) {
        api(lib) {
            exclude(group = "it.unimi.dsi")
            exclude(group = "com.google.guava")
            exclude(group = "com.google.code.gson")
            exclude(group = "io.netty")
        }
    }

    api("io.github.wasabithumb:jtoml:1.8.3")

    compileOnlyApi("io.wispforest:owo-lib-neoforge:${"owo_version"()}")
    testRuntimeOnly("io.wispforest:owo-lib-neoforge:${"owo_version"()}")
    accessTransformers("io.wispforest:owo-lib-neoforge:${"owo_version"()}")
    interfaceInjectionData("io.wispforest:owo-lib-neoforge:${"owo_version"()}")

    api("com.github.Elenterius.Fabiko:core:c23bda9bb9") { isTransitive = false }

    testImplementation(kotlin("test"))

    compileOnlyApi("net.caffeinemc:sodium-neoforge-mod:${"sodium_version"()}+mc1.21.1")
    //compileOnlyApi("maven.modrinth:sodium:mc1.21.1-0.6.13-neoforge")
    compileOnlyApi("maven.modrinth:iris:1.8.14-beta.1+1.21.1-neoforge")

    compileOnly(annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.3")!!)
    compileOnly(annotationProcessor("com.github.bawnorton.mixinsquared:mixinsquared-common:0.3.3")!!)

    compileOnly("dev.ryanhcode.sable:sable-common-${"minecraft_version"()}:${"sable_version"()}")
    compileOnly("dev.ryanhcode.sable-companion:sable-companion-common-${"minecraft_version"()}:${"sable_companion_version"()}")
    compileOnly("foundry.veil:veil-common-${"minecraft_version"()}:${"veil_version"()}")
    compileOnly("dev.simulated_team.simulated:simulated-common-${"minecraft_version"()}:${"sim_version"()}")

    //Vivecraft
    compileOnly("maven.modrinth:wGoQDPN5:magKtULB")

    //Camera Overhaul compat
    compileOnly("maven.modrinth:m0oRwcZx:rZdpFGSR")

    compileOnly("org.jcodec:jcodec:0.2.5")
    runtimeOnly("org.jcodec:jcodec:0.2.5")

    compileOnlyApi("com.zigythebird.playeranim:PlayerAnimationLibNeo:${property("pal_version")}") {
        isTransitive = false
    }
}

tasks.jar {
    from(file("licenses")) {
        include("*")
    }
}

operator fun String.invoke() = prop(this)
repositories {
    mavenCentral()
}