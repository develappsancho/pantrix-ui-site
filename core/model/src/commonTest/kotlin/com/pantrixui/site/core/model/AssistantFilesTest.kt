package com.pantrixui.site.core.model

import kotlin.test.Test
import kotlin.test.assertEquals

class AssistantFilesTest {
    private val origin = SiteAddress.origin

    @Test
    fun compose_multiplatform_s_documents_stand_at_the_site_s_root_and_its_files_on_its_release() {
        val files = AssistantFiles(Library.Multiplatform)
        assertEquals("$origin/mcp", files.mcp)
        assertEquals("$origin/llms.txt", files.llms)
        assertEquals("$origin/llms/pantrix-ui.json", files.json)
        assertEquals("$origin/llms/skills/pantrix-ui/SKILL.md", files.skill)
        val release = "https://github.com/${LibraryFacts.PACKAGES_REPOSITORY}/releases"
        assertEquals("$release/tag/v${LibraryFacts.RELEASE}", files.releasePage)
        assertEquals("$release/download/v${LibraryFacts.RELEASE}/${files.jar}", files.releaseFile(files.jar))
    }

    @Test
    fun the_other_library_s_stand_under_its_own_address_with_its_own_names() {
        val files = AssistantFiles(Library.Android)
        assertEquals("$origin/mcp/android", files.mcp)
        assertEquals("$origin/android/llms.txt", files.llms)
        assertEquals("$origin/android/llms/pantrix-ui-android.json", files.json)
        assertEquals("$origin/android/llms/skills/pantrix-ui-android/references", files.references)
        assertEquals("pantrix-ui-android-skill-${LibraryFacts.ANDROID_RELEASE}.zip", files.skillZip)
        assertEquals(
            "${LibraryFacts.ANDROID_REPOSITORY}/releases/download/v${LibraryFacts.ANDROID_RELEASE}/${files.jar}",
            files.releaseFile(files.jar)
        )
    }
}
