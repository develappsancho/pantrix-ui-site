enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
rootProject.name = "PantrixUISite"

@Suppress("UnstableApiUsage")
pluginManagement {
    // The convention plugins every module applies: Kotlin classes in build-logic, one for each kind of module.
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositories {
        // Pantrix UI Android's MCP server, which the site's server answers with too, and whose documents the components'
        // pages are written from. The library's own Maven repository, which asks for no token, holds what an app takes
        // and not the server: it is on GitHub Packages alone, read with the same token as Pantrix UI's.
        maven("https://maven.pkg.github.com/develappsancho/pantrix-ui-android") {
            name = "GitHubPackagesOfPantrixAndroid"
            credentials {
                username = providers.gradleProperty("GitHubPackagesUsername").orNull
                password = providers.gradleProperty("GitHubPackagesPassword").orNull
            }
            content { includeGroup("com.pantrixui.android") }
        }
        // Pantrix UI iOS's documents, which the components' pages of the library for SwiftUI are written from: the zip
        // attached to its release on GitHub, which asks for no token. It is no module of a Maven repository, and is
        // found by its name and its version alone.
        ivy("https://github.com/develappsancho/pantrix-ui-ios/releases/download") {
            name = "GitHubReleasesOfPantrixIos"
            patternLayout { artifact("[revision]/[artifact]-[revision].zip") }
            metadataSources { artifact() }
            content { includeGroup("com.pantrixui.ios") }
        }
        // Pantrix UI, and nothing else, from two places that the version in the catalogue chooses between: a release
        // from GitHub Packages, with the token in ~/.gradle/gradle.properties (GitHubPackagesUsername,
        // GitHubPackagesPassword); a -SNAPSHOT from the local Maven repository, published from the library's own.
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/develappsancho/pantrix-ui-cmp-package")
            credentials(PasswordCredentials::class)
            content { includeGroup("com.pantrixui") }
            mavenContent { releasesOnly() }
        }
        mavenLocal {
            content { includeGroup("com.pantrixui") }
            mavenContent { snapshotsOnly() }
        }
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Each platform's entry point, nothing but what starts the app there, and the composition root they all draw
// (:app:shared): the dependency graph, the shell and the navigation. The iOS app is the Xcode project in app/iosApp.
include(":app:androidApp")
include(":app:desktopApp")
include(":app:webApp")
include(":app:shared")

// What the features share. A feature depends on these, never on another feature.
include(":core:base")
include(":core:navigation")
include(":core:model")
include(":core:routing")
include(":core:i18n")
include(":core:designsystem")
include(":core:content")
include(":core:testing")

// One module for each kind of page.
include(":feature:libraries")
include(":feature:docs")
include(":feature:components")
include(":feature:home")
include(":feature:foundations")
include(":feature:theme")
include(":feature:adaptive")
include(":feature:ai")
include(":feature:references")
include(":feature:roadmap")
include(":feature:download")
include(":feature:search")

// The site's server, which runs beside it on its host: Pantrix UI's MCP server over HTTP, at /mcp.
include(":server")

// Programs that run at build time only.
include(":tools:content")
include(":tools:prerender")
include(":tools:render")
