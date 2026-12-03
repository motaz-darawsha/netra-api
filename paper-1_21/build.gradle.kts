dependencies {
    implementation(project(":core"))
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-20260511.115010-91")
}
dependencyLocking {
    // Paper's timestamped snapshot is pinned by its coordinate and artifact SHA-256 metadata instead.
    ignoredDependencies.add("io.papermc.paper:paper-api")
}
java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }
tasks.withType<JavaCompile>().configureEach { options.release.set(21) }
tasks.processResources { filesMatching("plugin.yml") { expand("version" to project.version) } }
tasks.jar {
    archiveFileName.set("Netra-Paper-1.21.11.jar")
    from(project(":core").sourceSets.main.get().output)
    manifest { attributes["Implementation-Version"] = project.version }
}
