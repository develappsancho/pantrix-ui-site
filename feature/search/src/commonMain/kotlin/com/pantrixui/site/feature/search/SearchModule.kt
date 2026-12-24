package com.pantrixui.site.feature.search

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** What the search is made of: its model, opened in a language and for a library. */
val searchModule: Module = module {
    viewModel { (language: Language, library: Library) -> SearchViewModel(language, get(), library) }
}
