import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

val name: String by project
val ideaVersion: String by project
val kotlinVersion: String by project
val javaVersion: String by project
val kotlinLanguageVersion: String by project
val kotlinTargetVersion: String by project
val pluginVerifierIdeVersions: String by project
val publishChannels: String by project

plugins {
    id("org.jetbrains.intellij.platform") version "2.7.2"
    id("com.adarshr.test-logger") version "3.2.0"
    id("org.jetbrains.kotlin.jvm") version "1.8.21"
    id("idea")
}

repositories {
    mavenLocal()
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "intellij-rainbow-brackets-lite"
    }

    publishing {
        token = System.getenv("token")
        channels = publishChannels.split(",").map { it.trim() }
    }

    pluginVerification {
        failureLevel = listOf(VerifyPluginTask.FailureLevel.COMPATIBILITY_PROBLEMS)
        ides {
            recommended()
        }
    }
}

tasks {
    runIde {
        systemProperties["idea.auto.reload.plugins"] = false
        jvmArgs = listOf(
            "-Xms512m",
            "-Xmx2048m",
        )
    }

    testlogger {
        theme = com.adarshr.gradle.testlogger.theme.ThemeType.MOCHA
    }

    jar {
        archiveBaseName.set("intellij-rainbow-brackets-lite")
    }
}

dependencies {
    intellijPlatform {
        create("IU", ideaVersion.removePrefix("IU-")) {
            useInstaller = false
        }

        bundledPlugins(
            "com.intellij.java",
            "com.intellij.java-i18n",
            "JavaScript",
            "com.intellij.database",
            "com.intellij.css",
            "com.intellij.platform.images",
            "org.intellij.groovy",
            "com.intellij.properties",
            "org.jetbrains.plugins.yaml",
            "org.jetbrains.kotlin",
        )

        plugins(
            "org.intellij.scala:2022.3.20",
            "Dart:223.8950",
            "org.jetbrains.plugins.ruby:223.8836.39",
            "com.jetbrains.php:223.8836.42",
            "com.jetbrains.sh:223.7571.125",
            "com.jetbrains.plugins.jade:223.7571.117",
            "org.jetbrains.plugins.go-template:223.7571.203",
            "Pythonid:223.8836.41",
            "com.tang:1.3.8-IDEA223",
        )

        testFramework(TestFrameworkType.Platform)
        testFramework(TestFrameworkType.Plugin.Java)
    }

    compileOnly(fileTree("libs"))
    testImplementation("io.kotest:kotest-assertions-core:5.5.0")
    testImplementation("junit:junit:4.13.2")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

tasks.withType<KotlinCompile> {
    kotlinOptions.languageVersion = kotlinLanguageVersion
    kotlinOptions.apiVersion = kotlinTargetVersion
    kotlinOptions.jvmTarget = javaVersion
    kotlinOptions.freeCompilerArgs = listOf("-Xskip-runtime-version-check", "-Xjsr305=strict")
}
