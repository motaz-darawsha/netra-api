plugins { base }

allprojects {
    group = "io.github.motazdarawsha.netra"
    version = providers.gradleProperty("releaseVersion").orElse("0.1.0-SNAPSHOT").get()
}

subprojects {
    apply(plugin = "java")
    dependencyLocking { lockAllConfigurations() }
    extensions.configure<JavaPluginExtension> {
        toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
    }
    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release.set(21)
    }
    tasks.withType<AbstractArchiveTask>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
}
