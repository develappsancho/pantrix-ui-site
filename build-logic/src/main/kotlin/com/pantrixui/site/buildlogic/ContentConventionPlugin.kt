package com.pantrixui.site.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.process.CommandLineArgumentProvider
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

/**
 * The site's content, written at build time by `:tools:content` from the pages in the repository's `content`
 * folder, and given to the module as its Compose resources: one JSON file for each page in each language, read when
 * the page is opened.
 *
 * It also gives the module `writeGuidePages`, run by hand when a library's guides change: it writes the guide pages in
 * `content` from the libraries' documents, and they are committed with the site.
 */
class ContentConventionPlugin : Plugin<Project> {
    override fun apply(target: Project): Unit = with(target) {
        val tool = configurations.create("siteContentTool") {
            isCanBeConsumed = false
            isCanBeResolved = true
        }
        dependencies.add(tool.name, dependencies.siteProject(":tools:content"))
        // The library's documents: the guides and the changelog in both languages. The jar alone, not what it runs on.
        val documents = configurations.create("siteLibraryDocuments") {
            isCanBeConsumed = false
            isCanBeResolved = true
            isTransitive = false
        }
        dependencies.add(documents.name, libs.pantrix.mcp)
        // The same documents of the library for Jetpack Compose, whose components the site shows with their own code.
        val androidDocuments = configurations.create("siteAndroidLibraryDocuments") {
            isCanBeConsumed = false
            isCanBeResolved = true
            isTransitive = false
        }
        dependencies.add(androidDocuments.name, libs.pantrix.android.mcp)
        // And those of the library for SwiftUI, the zip attached to its release.
        val iosDocuments = configurations.create("siteIosLibraryDocuments") {
            isCanBeConsumed = false
            isCanBeResolved = true
            isTransitive = false
        }
        dependencies.add(iosDocuments.name, libs.pantrix.ios.documents)

        val generate = tasks.register<GenerateSiteContent>("generateSiteContent") {
            group = "site"
            description = "Writes the site's pages as the JSON the app reads."
            classpath = tool
            mainClass.set(TOOL_MAIN)
            pagesDirectory.set(rootProject.layout.projectDirectory.dir("content"))
            libraryDocuments.from(documents)
            androidLibraryDocuments.from(androidDocuments)
            iosLibraryDocuments.from(iosDocuments)
            site.set(siteUrl)
            outputDirectory.set(layout.buildDirectory.dir("generated/siteContent"))
        }

        tasks.register<WriteGuidePages>("writeGuidePages") {
            group = "site"
            description = "Writes the guide pages in content/ from the libraries' guides. Run by hand."
            classpath = tool
            mainClass.set(GUIDES_MAIN)
            libraryDocuments.from(documents)
            androidLibraryDocuments.from(androidDocuments)
            iosLibraryDocuments.from(iosDocuments)
            contentDirectory.set(rootProject.layout.projectDirectory.dir("content"))
        }

        (extensions.getByType(ComposeExtension::class.java) as ExtensionAware)
            .extensions.configure<ResourcesExtension> {
                customDirectory("commonMain", generate.flatMap { it.outputDirectory })
            }
    }

    private companion object {
        const val TOOL_MAIN = "com.pantrixui.site.tools.content.MainKt"
        const val GUIDES_MAIN = "com.pantrixui.site.tools.content.GuidesMainKt"
    }
}

/**
 * Runs the content tool: the pages in [pagesDirectory] and the three libraries' documents in [libraryDocuments],
 * [androidLibraryDocuments] and [iosLibraryDocuments] in, the app's content in [outputDirectory] out.
 */
abstract class GenerateSiteContent : JavaExec() {
    /** The pages the site writes itself, in Markdown: `content/<language>/<route>.md`. */
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val pagesDirectory: DirectoryProperty

    /** The library's documents, the `com.pantrixui:mcp` jar: the guides and the changelog come from it. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val libraryDocuments: ConfigurableFileCollection

    /**
     * The documents of the library for Jetpack Compose, the `com.pantrixui.android:mcp` jar: its components and its
     * changelog.
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val androidLibraryDocuments: ConfigurableFileCollection

    /** The documents of the library for SwiftUI, the zip of its release: its components and its changelog. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val iosLibraryDocuments: ConfigurableFileCollection

    /** The site's address, with no slash at its end, which a page names as `{{site}}`. */
    @get:Input
    abstract val site: Property<String>

    /** Where the content goes: the Compose resources of the module, under `files/content`. */
    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    init {
        argumentProviders.add(
            CommandLineArgumentProvider {
                listOf(
                    "--pages",
                    pagesDirectory.get().asFile.absolutePath,
                    "--docs",
                    libraryDocuments.singleFile.absolutePath,
                    "--android-docs",
                    androidLibraryDocuments.singleFile.absolutePath,
                    "--ios-docs",
                    iosLibraryDocuments.singleFile.absolutePath,
                    "--site",
                    site.get(),
                    "--out",
                    outputDirectory.get().asFile.absolutePath
                )
            }
        )
    }
}

/**
 * Runs the content tool's guide writer: the libraries' guides in [libraryDocuments], [androidLibraryDocuments] and
 * [iosLibraryDocuments] in, the site's guide pages in [contentDirectory] out. The pages are the site's sources, so the
 * task has no outputs and runs whenever it is asked.
 */
abstract class WriteGuidePages : JavaExec() {
    /** The library's documents, the `com.pantrixui:mcp` jar: the guides in both languages come from it. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val libraryDocuments: ConfigurableFileCollection

    /** The documents of the library for Jetpack Compose, the `com.pantrixui.android:mcp` jar: its own guides. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val androidLibraryDocuments: ConfigurableFileCollection

    /** The documents of the library for SwiftUI, the zip of its release: its own guides. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val iosLibraryDocuments: ConfigurableFileCollection

    /**
     * The site's pages, `content/<language>/…`: the guides go under `docs/guides`, `android/docs/guides` and
     * `ios/docs/guides`.
     */
    @get:Internal
    abstract val contentDirectory: DirectoryProperty

    init {
        argumentProviders.add(
            CommandLineArgumentProvider {
                listOf(
                    "--docs",
                    libraryDocuments.singleFile.absolutePath,
                    "--android-docs",
                    androidLibraryDocuments.singleFile.absolutePath,
                    "--ios-docs",
                    iosLibraryDocuments.singleFile.absolutePath,
                    "--out",
                    contentDirectory.get().asFile.absolutePath
                )
            }
        )
    }
}
