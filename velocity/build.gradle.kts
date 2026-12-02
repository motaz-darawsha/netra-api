dependencies {
    implementation(project(":core"))
    compileOnly("com.velocitypowered:velocity-api:4.3.1") {
        exclude(group = "com.velocitypowered", module = "velocity-brigadier")
    }
    annotationProcessor("com.velocitypowered:velocity-api:4.3.1") {
        exclude(group = "com.velocitypowered", module = "velocity-brigadier")
    }
}
java { toolchain { languageVersion.set(JavaLanguageVersion.of(25)) } }
tasks.withType<JavaCompile>().configureEach { options.release.set(25) }
tasks.jar {
    archiveFileName.set("Netra-Velocity.jar")
    from(project(":core").sourceSets.main.get().output)
    manifest { attributes["Implementation-Version"] = project.version }
}
