pluginManagement { repositories { gradlePluginPortal(); mavenCentral() } }
dependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { mavenCentral(); maven("https://repo.papermc.io/repository/maven-public/") } }
rootProject.name = "netra-api"
include("core", "paper-1_21", "paper-26", "velocity", "integration-tests")
