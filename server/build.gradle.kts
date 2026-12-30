import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("site.server")
    alias(libs.plugins.shadow) apply false
}

// Pantrix UI Android's MCP server with the MCP SDK it is built with, under a name of its own. The two libraries are
// released apart, each on the SDK of its day, and a class path holds one: with Android's 0.17.0 there, Pantrix UI's
// server, built on 0.16.0, answered no tool. Once both are on one SDK again, `implementation` takes it as it is.
val androidMcp: Configuration by configurations.creating {
    isCanBeConsumed = false
}
val androidMcpJar by tasks.registering(ShadowJar::class) {
    group = "site"
    description = "Packs Pantrix UI Android's MCP server with its own MCP SDK."
    configurations.set(listOf(androidMcp))
    dependencies {
        include(dependency("com.pantrixui.android:mcp:.*"))
        include(dependency("io.modelcontextprotocol:.*:.*"))
    }
    relocate("io.modelcontextprotocol", "com.pantrixui.android.sdk.modelcontextprotocol")
    archiveFileName.set("android-mcp-${libs.versions.pantrixAndroid.get()}.jar")
    destinationDirectory.set(layout.buildDirectory.dir("androidMcp"))
}

dependencies {
    implementation(libs.pantrix.mcp) {
        // The MCP SDK brings Ktor for transports of its own, which this server does not use: Spring serves HTTP, and
        // PantrixMcp.http() answers it. The SDK reaches Ktor elsewhere only to match a resource template, and Pantrix
        // UI's server has none. McpEndpointTest asks for each kind of message without it.
        exclude(group = "io.ktor")
    }
    // The same server for the library for Jetpack Compose, at an address of its own.
    androidMcp(libs.pantrix.android.mcp) {
        exclude(group = "io.ktor")
    }
    implementation(files(androidMcpJar))
    implementation(libs.spring.boot.starter.webflux)
    implementation(libs.kotlinx.coroutines.reactor)
    // Pantrix UI iOS's documents, which the server reads itself for its MCP server.
    implementation(libs.kotlinx.serialization.json)
    // The site's page that asks the servers, whose reading of Pantrix UI iOS's answers is tested against them.
    testImplementation(projects.core.content)
}
