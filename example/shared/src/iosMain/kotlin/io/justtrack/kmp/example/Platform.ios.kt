package io.justtrack.kmp.example

import platform.Foundation.NSLog

// NSLog rather than println: println only reaches Xcode's console when Xcode started the app. The line is the format
// because NSLog("%@", line) crashes: Kotlin/Native doesn't pass the String as an NSString there.
internal actual fun log(line: String) {
    NSLog(line.replace("%", "%%"))
}
