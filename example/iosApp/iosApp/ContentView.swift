import Shared
import SwiftUI

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        ExampleViewControllerKt.exampleViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
