pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.7"

    // 26.1+ поставляется необфусцированным: плагин сам подставляет fabric-loom вместо
    // fabric-loom-remap по предикату sc.current.parsed > "26".
    id("dev.kikugie.loom-back-compat") version "0.4.2"

    // Toolchain на Java 17/21/25 (зависит от узла) — качается автоматически.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Узел на каждую пару «игра — Iris»: внутри пары рендер не меняется, один jar подходит всем.
        versions("1.21.1", "1.21.3", "1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11")
        version("26.1.x", "26.1.2")

        // Версия, в состоянии которой лежит общий src/ в git.
        vcsVersion = "1.21.11"
    }
}

rootProject.name = "polyfill-mod"
