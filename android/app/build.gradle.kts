plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.dani_co_cn.wehentracker"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.dani_co_cn.wehentracker"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "io.github.dani_co_cn.wehentracker.SmokeTest"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Reproducible build: no git state or dependency list in the APK
    buildTypes {
        release {
            isMinifyEnabled = false
            vcsInfo.include = false
        }
    }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

/** Copies the web page into the app unchanged. The index.html in the repository root is the only source. */
abstract class CopyPage : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val page: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        page.get().asFile.copyTo(outputDir.file("index.html").get().asFile, overwrite = true)
    }
}

val copyPage = tasks.register<CopyPage>("copyPage") {
    page = rootProject.layout.projectDirectory.file("../index.html")
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyPage, CopyPage::outputDir)
    }
}
