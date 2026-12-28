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
                            try? await Task.sleep(nanoseconds: 600_000_000)
                            await MainActor.run {
                                withAnimation(.easeInOut(duration: 0.3)) {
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
    @State private var visible = false
    var body: some View {
        ZStack {
            Color("SaatLaunchBackground").ignoresSafeArea()
            Circle()
                .stroke(Color(hex: "#DCE5D3"), lineWidth: 1)
                .frame(width: 166, height: 166)
            Image("SaatLaunchMark")
                .resizable().scaledToFit()
                .frame(width: 120, height: 120)
                .scaleEffect(visible ? 1 : 0.96)
        }
        .onAppear { withAnimation(.easeOut(duration: 0.4)) { visible = true } }
        .accessibilityLabel(Text("Sāat"))
    }
}
