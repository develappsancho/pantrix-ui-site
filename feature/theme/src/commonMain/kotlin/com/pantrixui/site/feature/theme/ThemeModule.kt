package com.pantrixui.site.feature.theme

import com.pantrixui.site.core.model.Library
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** What the theme builder is made of: its model, given the library its Kotlin is first written for. */
val themeModule: Module = module {
    viewModel { (library: Library) -> ThemeViewModel(library) }
}
