package com.pantrixui.site.feature.components

import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * What the components' pages are made of: a model for the list, given its language and its library, and one for a
 * component's page.
 */
val componentsModule: Module = module {
    viewModel { (language: Language, library: Library) -> ComponentsViewModel(language, get(), library) }
    viewModel { (key: String, language: Language, library: Library) ->
        ComponentViewModel(key, language, get(), library)
    }
}
