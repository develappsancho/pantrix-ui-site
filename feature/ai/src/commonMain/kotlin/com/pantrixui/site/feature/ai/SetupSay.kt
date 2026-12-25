package com.pantrixui.site.feature.ai

import com.pantrixui.site.core.designsystem.BySize
import com.pantrixui.site.core.model.AssistantFiles
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.SiteAddress
import com.pantrixui.site.core.model.Words

/** The words of the page's setup, in each language and each size: its steps and each assistant's lines. */
internal object SetupSay {
    val SetupTitle = BySize(Words("Set it up in a minute", "Bir dakikada kur"), phone = Words("Set it up", "Kur"))

    /** The setup's lead, the address of [library]'s server in it. */
    fun lead(library: Library): BySize<Words> = if (library == Library.Ios) {
        AiInSwift.setupLead(shortAddressOf(library))
    } else {
        leadWithTheJar(library)
    }

    private fun leadWithTheJar(library: Library): BySize<Words> = BySize(
        Words(
            "The server answers at ${shortAddressOf(library)}, so an assistant needs nothing but the address. " +
                "Its jar, among the files below, runs it on your own machine instead, on JDK 17 or newer.",
            "Sunucu ${shortAddressOf(library)} adresinde cevap verir; bir asistana adresten başkası gerekmez. " +
                "Aşağıdaki dosyalardaki jar'ı onu kendi makinende de çalıştırır, JDK 17 ya da üstünde."
        ),
        tablet = Words(
            "An assistant needs only the address; the jar runs the server on your machine.",
            "Asistana yalnızca adres gerekir; jar sunucuyu kendi makinende çalıştırır."
        ),
        phone = Words(
            "The address is all an assistant needs.",
            "Bir asistana adres yeter."
        )
    )

    /** The steps of [library]'s setup, a desktop's alone. */
    fun steps(library: Library): List<Step> {
        val files = AssistantFiles(library)
        return listOf(
            Step(Words("Give your assistant the address, ", "Asistanına adresi ver: "), shortAddressOf(library)),
            if (library == Library.Ios) {
                Step(
                    Words(
                        "Or build the package's own server on your Mac: ",
                        "Ya da paketin kendi sunucusunu Mac'inde derle: "
                    ),
                    AiInSwift.SERVER,
                    "${library.repository}/tree/${library.release}/${AiInSwift.SERVER}"
                )
            } else {
                Step(
                    Words("Or download the jar from the release, ", "Ya da jar'ı sürümden indir: "),
                    files.jar,
                    files.releaseFile(files.jar)
                )
            },
            Step(
                Words(
                    "Unzip the skill into the project's .claude/skills, so the team gets it through git: ",
                    "Beceriyi projenin .claude/skills klasörüne aç, ekip git'ten alsın: "
                ),
                files.skillZip,
                files.releaseFile(files.skillZip)
            ),
            Step(
                Words(
                    "Ask for a screen: the assistant loads the skill and calls the tools.",
                    "Bir ekran iste: asistan beceriyi yükler ve araçları çağırır."
                )
            )
        )
    }

    val Fewer = Words("Fewer tools, fewer wrong turns. ", "Daha az araç, daha az yanlış dönüş. ")
    val FewerEnd = Words(
        " opens the jar's server with those two alone.",
        " jar'ın sunucusunu yalnızca o ikisiyle açar."
    )
}

/** The address of [library]'s server with no scheme, as a sentence names it. */
private fun shortAddressOf(library: Library): String = SiteAddress.mcpOf(library).substringAfter("://")
