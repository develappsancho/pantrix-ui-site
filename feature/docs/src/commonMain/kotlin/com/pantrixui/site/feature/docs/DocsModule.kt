package com.pantrixui.site.feature.docs

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * What the documentation's pages are made of: a model for each page, given its route, its language and its library, and
 * one for the guides page and the changelog, given their language and their library.
 */
val docsModule: Module = module {
    viewModel { (route: Route, language: Language, library: Library) -> DocViewModel(route, language, get(), library) }
    viewModel { (language: Language, library: Library) -> GuidesViewModel(language, get(), library) }
    viewModel { (language: Language, library: Library) -> ChangelogViewModel(language, get(), library) }
}
