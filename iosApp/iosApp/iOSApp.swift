import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    
    init() {
        KoinInitKt.doInitKoin()
        // Initialize Crashlytics during app startup (Requirements: 5.1, 5.2)
        CrashlyticsReporter.shared.doInitialize()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}