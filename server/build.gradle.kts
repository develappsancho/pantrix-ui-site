import org.springframework.boot.gradle.tasks.bundling.BootJar

plugins {
    id("site.server")
}

dependencies {
    implementation(libs.pantrix.mcp) {
        // The MCP SDK brings Ktor for transports of its own, which this server does not use: Spring serves HTTP, and
        // PantrixMcp.http() answers it. The SDK reaches Ktor elsewhere only to match a resource template, and Pantrix
        // UI's server has none. McpEndpointTest asks for each kind of message without it.
        exclude(group = "io.ktor")
    }
    // The same server for the library for Jetpack Compose, at an address of its own.
    implementation(libs.pantrix.android.mcp) {
        exclude(group = "io.ktor")
    }
    implementation(libs.spring.boot.starter.webflux)
    implementation(libs.kotlinx.coroutines.reactor)
    // Pantrix UI iOS's documents, which the server reads itself for its MCP server.
    implementation(libs.kotlinx.serialization.json)
    // The site's page that asks the servers, whose reading of Pantrix UI iOS's answers is tested against them.
    testImplementation(projects.core.content)
}

// The two libraries name their servers alike, mcp-<version>.jar, and a jar holds a name once, which they share when
// their versions are the same: Jetpack Compose's gets its own.
tasks.named<BootJar>("bootJar") {
    rootSpec.filesMatching("**/mcp-*.jar") {
        if (Regex("pantrixui[./]android") in file.invariantSeparatorsPath) name = "android-$name"
    }
}
