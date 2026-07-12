plugins {
	id("java")
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.intellij)
}

group = "com.chopeks"
version = "1.1.1"

configurations.all {
	exclude("org.jetbrains.compose.material")
}

repositories {
	mavenCentral()
	intellijPlatform {
		defaultRepositories()
	}
	gradlePluginPortal()
	google()
	maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
	maven("https://packages.jetbrains.team/maven/p/kpm/public")
}

sourceSets["main"].java.srcDirs("src/main/kotlin", "src/main/gen")

dependencies {
	intellijPlatform {
		intellijIdea("2026.1")
		bundledPlugin("com.intellij.java")
//		bundledPlugin("org.intellij.intelliLang") // language injections, TODO?
	}
}

intellijPlatform {
	buildSearchableOptions = true
	pluginConfiguration {
		ideaVersion {
			sinceBuild = "261"
			untilBuild = "999"
		}

		changeNotes = """
            Initial version
        """.trimIndent()
	}
}

tasks {
	withType<JavaCompile> {
		sourceCompatibility = "21"
		targetCompatibility = "21"
	}
}

kotlin {
	jvmToolchain(21)
	sourceSets {
		all {
			languageSettings {
				optIn("org.jetbrains.jewel.ExperimentalJewelApi")
				optIn("androidx.compose.ui.ExperimentalComposeUiApi")
			}
		}
	}
}