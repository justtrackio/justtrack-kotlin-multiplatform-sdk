package io.justtrack.kmp.example

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/** Returns a new view controller that shows [ExampleScreen]. */
fun exampleViewController(): UIViewController = ComposeUIViewController { ExampleScreen() }
