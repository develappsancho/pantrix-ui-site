package com.pantrixui.site.feature.libraries

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** What the start pages of the libraries for one platform are made of: their model, given the line it copies. */
val librariesModule: Module = module {
    viewModel { (install: String) -> LibraryViewModel(install) }
}
