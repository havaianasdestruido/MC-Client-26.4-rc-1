pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

plugins {
    // Lets Gradle auto-provision the Java 25 toolchain when it is not installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        // Minecraft's own libraries: brigadier, datafixerupper, authlib, jtracy, ...
        maven("https://libraries.minecraft.net") {
            content {
                includeGroupByRegex("com\\.mojang.*")
            }
        }
    }
}

rootProject.name = "minecraft-client"
