package com.pantrixui.site

import com.pantrixui.site.core.base.BaseViewModel
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library

/**
 * The model of the site's frame: the language, the library, the theme and the menu.
 *
 * @param language the language the site opens in: the address's on the web, the system's elsewhere.
 * @param library the library its address names, or null where it names none: the one [memory] keeps then, or Compose
 *   Multiplatform's.
 * @param memory where that choice is kept.
 */
class SiteViewModel(
    language: Language,
    library: Library? = null,
    private val memory: LibraryMemory = NoLibraryMemory
) : BaseViewModel<SiteUiState, SiteAction, SiteEffect>(
        SiteUiState(language, library ?: memory.read() ?: Library.Multiplatform)
    ) {
    override fun handle(action: SiteAction) {
        when (action) {
            is SiteAction.ToggleTheme -> updateState { copy(dark = !(dark ?: action.systemDark)) }

            is SiteAction.ChooseLanguage -> updateState { copy(language = action.language) }

            is SiteAction.ChooseLibrary -> {
                memory.write(action.library)
                updateState { copy(library = action.library) }
            }

            is SiteAction.ShowLibrary -> updateState { copy(library = action.library) }

            SiteAction.OpenMenu -> updateState { copy(menuOpen = true) }

            SiteAction.CloseMenu -> updateState { copy(menuOpen = false) }
        }
    }
}
