pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Android(Internals"
include(":app")
include(":processdeath")
include(":localboundservices")
include(":boundservicemesssengerapiapp1")
include(":boundservicemesssengerapiapp2")
include(":aidlexampleapp1")
include(":aidlexampleapp2")
include(":dictionarycontentprovider")
include(":dictionaryclientapp")
include(":internalexternalstorageexample")
