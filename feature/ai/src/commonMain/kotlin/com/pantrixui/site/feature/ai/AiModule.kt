package com.pantrixui.site.feature.ai

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

/**
 * What the pages for coding assistants are made of: their models, each given its language, and the one that asks a
 * library's server the library too.
 */
val aiModule: Module = module {
    viewModel { (language: Language) -> AiViewModel(language, get()) }
    viewModel { (language: Language, library: Library) ->
        AskViewModel(language, get { parametersOf(library) })
    }
}
