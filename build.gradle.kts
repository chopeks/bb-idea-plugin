plugins {
	id("java")
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.intellij)
}

group = "com.chopeks"
version = "1.1.3"

configurations.all {
	exclude("org.jetbrains.compose.material")
}

repositories {
	mavenCentral()
	intellijPlatform {
		defaultRepositories()
		snapshots()
	}
	gradlePluginPortal()
	google()
}

sourceSets["main"].java.srcDirs("src/main/kotlin", "src/main/gen")

dependencies {
	intellijPlatform {
		intellijIdea("2026.3") {
			useInstaller.set(false)
		}
		bundledPlugin("com.intellij.java")
//		bundledPlugin("org.intellij.intelliLang") // language injections, TODO?
	}
}

intellijPlatform {
	buildSearchableOptions = true
	pluginConfiguration {
		ideaVersion {
			sinceBuild = "263"
			untilBuild = "999"
		}

		changeNotes = """
            Initial version
        """.trimIndent()
	}
}

tasks {
	withType<JavaCompile> {
		sourceCompatibility = "25"
		targetCompatibility = "25"
	}
}

kotlin {
	jvmToolchain(25)
	sourceSets {
		all {
			languageSettings {
				optIn("org.jetbrains.jewel.ExperimentalJewelApi")
				optIn("androidx.compose.ui.ExperimentalComposeUiApi")
			}
		}
	}
}
