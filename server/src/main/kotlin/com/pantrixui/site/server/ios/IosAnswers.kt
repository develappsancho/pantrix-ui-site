package com.pantrixui.site.server.ios

/** The answers to the tools' questions, out of Pantrix UI iOS's documents. */
internal class IosAnswers(val documents: IosDocuments = IosDocuments()) {
    val components = IosComponents(documents)
    val api = IosApi(documents)
    val pages = IosPages(documents)
    val examples = IosExamples(documents, components)
}
