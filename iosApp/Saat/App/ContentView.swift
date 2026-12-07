//
//  ContentView.swift
//  Sāat
//
//  Created by Elmee on 25/04/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import SwiftUI

struct ContentView: View {
    @Environment(\.appContainer) private var container
    @Environment(\.scenePhase) private var scenePhase
    @AppStorage("hasCompletedOnboarding") private var hasCompletedOnboarding = false
    @State private var isSplashActive = true

    var body: some View {
        Group {
            if isSplashActive {
                SplashScreenView()
                    .onAppear {
                        Task {
                            try? await Task.sleep(nanoseconds: 2_000_000_000)
                            await MainActor.run {
                                withAnimation(.easeInOut(duration: 0.5)) {
                                    isSplashActive = false
                                }
                            }
                        }
                    }
            } else if hasCompletedOnboarding == false {
                OnboardingView()
            } else {
                RootTabView()
            }
        }
        .preferredColorScheme(.light)
        .tint(Color.Token.deepEmerald)
        .task(id: hasCompletedOnboarding) {
            guard hasCompletedOnboarding else { return }
            container?.warmChapterCatalog()
            _ = await DailyVerseNotificationCoordinator.refreshIfNeeded(container: container)
        }
        .onChange(of: scenePhase) { _, phase in
            if phase == .background {
                PrayerBackgroundRefresh.scheduleNext()
            }
            guard phase == .active, hasCompletedOnboarding else { return }
            Task {
                _ = await DailyVerseNotificationCoordinator.refreshIfNeeded(container: container)
            }
        }
    }
}

struct SplashScreenView: View {
    @State private var scale = 0.8
    @State private var opacity = 0.0
    
    var body: some View {
        ZStack {
            Color.white.ignoresSafeArea()
            
            VStack {
                Image("SaatLogo")
                    .resizable()
                    .scaledToFit()
                    .frame(height: 180)
            }
            .scaleEffect(scale)
            .opacity(opacity)
            .onAppear {
                withAnimation(.easeOut(duration: 1.5)) {
                    scale = 1.0
                    opacity = 1.0
                }
            }
        }
    }
}
