plugins {
    id("com.gtnewhorizons.gtnhconvention")
}

// External release numbering (v6, v7, ...) is decoupled from the mod's internal version:
// other mods declare numeric FML ranges for hodgepodge (e.g. Angelica requires
// hodgepodge@[2.4.4,)), which a "v6" version string does not satisfy. Map the git tag
// v<N> to the internal version <N>.0.0 (Tags.VERSION, mcmod.info, publishing metadata),
// while artifact file names keep the external form Hodgepodge-v<N>.jar.
val externalVersionMatch = Regex("""^v(\d+)$""").matchEntire(version.toString())
if (externalVersionMatch != null) {
    val releaseNumber = externalVersionMatch.groupValues[1]
    version = "$releaseNumber.0.0"
    extensions.extraProperties.set("modVersion", version.toString())
    tasks.withType<AbstractArchiveTask>().configureEach {
        archiveVersion.convention("v$releaseNumber")
    }
}

minecraft {
    //extraRunJvmArguments.add("-Dhodgepodge.debugtextures=true")
    //extraRunJvmArguments.add("-DquickPlaySingleplayer=latest")
    //extraRunJvmArguments.add("-DquickPlayMultiplayer=localhost:25565")
    //extraRunJvmArguments.add("-Dhodgepodge.dumpClass=true")
    //extraRunJvmArguments.add("-Dhodgepodge.logModTimes=true")
    //extraRunJvmArguments.add("-Dhodgepodge.logEventTimes=true")
    //extraRunJvmArguments.add("-Dhodgepodge.logConfigTimes=true")
    //extraRunJvmArguments.add("-Dhodgepodge.logEnumValues=true")
    //extraRunJvmArguments.add("-Dhodgepodge.logIntervalEnumValues=500")
    //extraRunJvmArguments.add("-Dhodgepodge.logStacktraceEnumValues=true")
    /*extraRunJvmArguments.addAll(
        "-Dlegacy.debugClassLoading=true",
        "-Dlegacy.debugClassLoadingFiner=true",
        "-Dlegacy.debugClassLoadingSave=true")*/
    // extraRunJvmArguments.addAll("-Drfb.dumpLoadedClasses=true", "-Drfb.dumpLoadedClassesPerTransformer=true")
}

tasks.processResources {
    inputs.property("version", project.version.toString())
    filesMatching("META-INF/rfb-plugin/*") {
        expand("version" to project.version.toString())
    }
}
