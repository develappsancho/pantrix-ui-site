package com.pantrixui.site

import androidx.compose.ui.window.ComposeUIViewController
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIViewController

/** The site as the iOS app shows it: what its Swift entry point puts on screen. */
@Suppress("ktlint:standard:function-naming", "FunctionNaming") // Swift calls it by this name, as a type's would be.
fun MainViewController(): UIViewController {
    val defaults = NSUserDefaults.standardUserDefaults
    startSiteKoin(
        libraryMemoryModule(
            TextLibraryMemory(
                read = { defaults.stringForKey(TextLibraryMemory.KEY) },
                write = { defaults.setObject(it, forKey = TextLibraryMemory.KEY) }
            )
        )
    )
    return ComposeUIViewController { SiteApp() }
}
