import Shared
import SwiftUI

@main
struct ExampleApp: App {
    init() {
        ExampleSdk_iosKt.initializeSdk()
    }

    var body: some Scene {
        WindowGroup {
            ContentView().ignoresSafeArea()
        }
    }
}
