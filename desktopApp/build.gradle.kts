import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.pdfbox)
    testImplementation(libs.junit)
}

tasks.register("desktopTest") {
    dependsOn("test")
}

val rawAppVersion = providers.gradleProperty("appVersion").orElse("1.3.2").get()
val resolvedAppVersion = rawAppVersion.split('.').let { parts ->
    val major = parts.getOrNull(0)?.toIntOrNull() ?: 1
    val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
    "$major.$minor.$patch"
}

compose.desktop {
    application {
        mainClass = "com.sumeshnandha.pdfstudio.desktop.MainKt"
        jvmArgs += listOf(
            "-Dskiko.renderApi=OPENGL",
            "-Dsumitpdf.version=$resolvedAppVersion",
            "-XX:+UseG1GC",
            "-XX:MaxGCPauseMillis=20",
            "-Xms128m",
            "-Xmx1536m"
        )

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "SumitPDF"
            packageVersion = resolvedAppVersion
            description = "SumitPDF - Free Offline Windows PDF Editor"
            vendor = "Sumesh Nandha"

            windows {
                menuGroup = "SumitPDF"
                perUserInstall = true
                upgradeUuid = "8f2a9c40-6b7c-4f2d-9e3a-2b1c4d5e6f70"
                iconFile.set(project.file("src/main/resources/sumitpdf.ico"))
            }
        }
    }
}
