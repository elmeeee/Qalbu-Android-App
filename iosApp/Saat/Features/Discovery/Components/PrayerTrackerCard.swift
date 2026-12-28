//
//  PrayerTrackerCard.swift
//  Saat
//
//  Created by Elmee on 25/06/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import SwiftUI

struct PrayerTrackerCard: View {
    @ObservedObject var viewModel: PrayerTrackerViewModel
    let onOpenCalendar: () -> Void
    var prayerPaused = false
    @ObservedObject private var languageManager = AppLanguageManager.shared


    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            // Header: Today's Journey & Calendar Streak Icon
            HStack(alignment: .center) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(languageManager.localize("todays_journey_title"))
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(Color(hex: 0xFF1E_293B))

                    Text(languageManager.localize("todays_journey_subtitle"))
                        .font(.system(size: 13, weight: .regular))
                        .foregroundColor(Color(hex: 0xFF64_748B))
                }

                Spacer()

                Button(action: onOpenCalendar) {
                    Image(systemName: "calendar")
                        .font(.system(size: 20, weight: .medium))
                        .foregroundColor(SaatTokens.Colors.homeDarkGreen)
                        .padding(8)
                }
                .accessibilityLabel(languageManager.localize("prayer_calendar_title"))
            }

            // 4 Circular Journey Badges Row
            HStack(spacing: 0) {
                ForEach(["prayer", "quran", "dhikr", "sunnah"], id: \.self) { badge in
                    JourneyBadgeView(
                        label: languageManager.localize("journey_badge_" + badge),
                        isCompleted: viewModel.journeyBadges.contains(badge),
                        onClick: {
                            guard badge != "prayer" || !prayerPaused else { return }
                            UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                            withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                                viewModel.toggleJourneyBadge(badge)
                            }
                        }
                    )
                    .opacity(badge == "prayer" && prayerPaused ? 0.5 : 1)
                    .frame(maxWidth: .infinity)
                }
            }

            // Inner Quran Quote Card
            HStack(alignment: .center, spacing: 12) {
                Image("mascot_reading")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 80, height: 80)

                VStack(alignment: .leading, spacing: 6) {
                    Text(HomeQuote.text(for: languageManager.currentLanguage))
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(Color(hex: 0xFF1E_293B))
                        .lineSpacing(3)

                    Text(HomeQuote.reference(for: languageManager.currentLanguage))
                        .font(.system(size: 11.5, weight: .medium))
                        .foregroundColor(Color(hex: 0xFF64_748B))
                }
            }
            .padding(14)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(hex: 0xFFFF_FDF7))
            .cornerRadius(20)
            .overlay(
                RoundedRectangle(cornerRadius: 20)
                    .stroke(Color(hex: 0xFFF3_EDE2), lineWidth: 1)
            )
        }
        .padding(18)
        .background(SaatTokens.Colors.journeyCardBg)
        .cornerRadius(24)
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .stroke(Color(hex: 0xFFF0_EBE1).opacity(0.6), lineWidth: 1)
        )
    }
}

// MARK: - Journey Badge
private struct JourneyBadgeView: View {
    let label: String
    let isCompleted: Bool
    let onClick: () -> Void

    var body: some View {
        Button(action: onClick) {
            VStack(spacing: 6) {
                ZStack {
                    Circle()
                        .fill(isCompleted ? Color(hex: 0xFFE6_F4EA) : Color(hex: 0xFFF7_F4E9))
                        .frame(width: 56, height: 56)
                        .overlay(
                            Circle()
                                .stroke(isCompleted ? Color(hex: 0xFFB8_E0C4) : Color(hex: 0xFFEC_E4D5), lineWidth: 1)
                        )

                    if isCompleted {
                        ZStack {
                            Circle()
                                .fill(SaatTokens.Colors.homeDarkGreen)
                                .frame(width: 24, height: 24)

                            Image(systemName: "checkmark")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(.white)
                        }
                    } else {
                        Circle()
                            .stroke(SaatTokens.Colors.homeDarkGreen.opacity(0.65), lineWidth: 2)
                            .frame(width: 18, height: 18)
                    }
                }

                Text(label)
                    .font(.system(size: 12, weight: isCompleted ? .bold : .semibold))
                    .foregroundColor(isCompleted ? SaatTokens.Colors.homeDarkGreen : Color(hex: 0xFF47_5569))
            }
            .padding(4)
        }
        .buttonStyle(.plain)
    }
}

/// Q.S. Al-Hijr 15:99 in each supported language. Kept here because the shared
/// strings module does not carry this line.
enum HomeQuote {
    static func text(for language: AppLanguage) -> String {
        switch language {
        case .english: return "\"And worship your Lord until there comes to you the certainty.\""
        case .indonesian: return "\"Dan sembahlah Tuhanmu sampai yakin (ajal) datang kepadamu.\""
        case .malay: return "\"Dan sembahlah Tuhanmu sehingga datang kepadamu yang diyakini (maut).\""
        }
    }

    static func reference(for language: AppLanguage) -> String {
        switch language {
        case .indonesian, .malay: return "Al-Hijr 15:99"
        case .english: return "Al-Hijr 15:99"
        }
    }
}
