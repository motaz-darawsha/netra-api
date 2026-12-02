dependencies {
    implementation(project(":core"))
    compileOnly("io.papermc.paper:paper-api:26.1.2.build.74-stable")
}
java { toolchain { languageVersion.set(JavaLanguageVersion.of(25)) } }
tasks.withType<JavaCompile>().configureEach { options.release.set(25) }
tasks.processResources { filesMatching("plugin.yml") { expand("version" to project.version) } }
tasks.jar {
    archiveFileName.set("Netra-Paper-26.x.jar")
    from(project(":core").sourceSets.main.get().output)
    manifest { attributes["Implementation-Version"] = project.version }
}
