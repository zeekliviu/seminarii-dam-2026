import javax.xml.parsers.DocumentBuilderFactory

plugins {
    id("com.android.application") version "9.1.1"
}

android {
    namespace = "ro.ase.dam.examen"
    compileSdk = 37
    defaultConfig {
        applicationId = "ro.ase.dam.examen.p2.g1088"
        minSdk = 24
        targetSdk = 37
    }
    buildFeatures { viewBinding = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

val androidRuntime = configurations.create("androidRuntime") { isTransitive = false }
dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.room:room-runtime:2.8.4")
    annotationProcessor("androidx.room:room-compiler:2.8.4")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    androidRuntime("org.robolectric:android-all-instrumented:17-robolectric-16653203-i7")
}

val runtimeDir = layout.buildDirectory.dir("android-runtime")
val prepareRuntime = tasks.register<Sync>("prepareRuntime") {
    from(androidRuntime)
    into(runtimeDir)
}
tasks.withType<Test>().configureEach {
    dependsOn(prepareRuntime)
    outputs.upToDateWhen { false }
    maxHeapSize = "1536m"
    systemProperty("robolectric.offline", "true")
    var localRuntime = runtimeDir.get().asFile.absolutePath
    if (File.separatorChar == '\\' && localRuntime.any { it == ' ' || it.code > 127 }) {
        val shortApp = providers.exec {
            workingDir(projectDir)
            commandLine("cmd.exe", "/d", "/c", "for %I in (.) do @echo %~fsI")
        }.standardOutput.asText.get().trim()
        localRuntime = File(shortApp, "build/android-runtime").absolutePath
        check(localRuntime.none { it == ' ' || it.code > 127 }) {
            "Mutați proiectul într-un folder fără spații sau diacritice în cale."
        }
    }
    systemProperty("robolectric.dependency.dir", localRuntime)
    systemProperty("user.home", layout.buildDirectory.dir("empty-user").get().asFile.absolutePath)
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.SHORT
    }
}

tasks.withType<Test>().matching { it.name == "testDebugUnitTest" }.configureEach {
    ignoreFailures = true
    reports.junitXml.required.set(true)
    val results = reports.junitXml.outputLocation
    val score = layout.buildDirectory.file("reports/punctaj.txt")
    outputs.file(score)
    doFirst { score.get().asFile.delete() }
    doLast {
        val report = results.get().file("TEST-ro.ase.dam.examen.Proba2Test.xml").asFile
        check(report.isFile) { "Lipsește raportul Proba2Test. Verificați rularea testelor." }
        val parser = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val xml = parser.parse(report)
        val output = xml.getElementsByTagName("system-out").item(0)?.textContent.orEmpty()
        val summary = output.lineSequence().dropWhile { !it.startsWith("PUNCTAJ ESTIMAT:") }
            .joinToString("\n").trim()
        check(summary.isNotEmpty()) { "Testele nu au produs un punctaj. Verificați erorile din Proba2Test." }
        score.get().asFile.writeText(summary + "\n")
        logger.quiet("\n$summary\n")

        val failures = xml.getElementsByTagName("failure")
        val assertions = setOf("java.lang.AssertionError", "org.junit.ComparisonFailure")
        check((0 until failures.length).all {
            failures.item(it).attributes.getNamedItem("type").nodeValue in assertions
        } && xml.getElementsByTagName("error").length == 0) {
            "A apărut o eroare de execuție. Verificați raportul Proba2Test."
        }
        report.parentFile.listFiles().orEmpty().filter {
            it != report && it.name.startsWith("TEST-") && it.extension == "xml"
        }.forEach {
            val suite = parser.parse(it).documentElement
            check(suite.getAttribute("failures") == "0" && suite.getAttribute("errors") == "0") {
                "Test eșuat în afara baremului: ${it.name}"
            }
        }
    }
}

tasks.register<Zip>("zipPentruMoodle") {
    group = "examen"
    archiveFileName.set("Solutie_Nume_Prenume.zip")
    destinationDirectory.set(rootProject.layout.projectDirectory.dir("moodle"))
    from("src/main") { into("app/src/main") }
}
