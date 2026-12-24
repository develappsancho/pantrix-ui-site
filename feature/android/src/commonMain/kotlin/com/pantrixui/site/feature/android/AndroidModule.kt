package com.pantrixui.site.feature.android

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** What the start page of Pantrix UI Android is made of: its model. */
val androidModule: Module = module {
    viewModel { AndroidViewModel() }
}
