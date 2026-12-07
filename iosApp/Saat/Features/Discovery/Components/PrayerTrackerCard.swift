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
    @ObservedObject private var languageManager = AppLanguageManager.shared

    @State private var isPrayerDone: Bool = false
    @State private var isQuranDone: Bool = false
    @State private var isDhikrDone: Bool = false
    @State private var isSunnahDone: Bool = false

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
                JourneyBadgeView(
                    label: languageManager.localize("journey_badge_prayer"),
                    isCompleted: isPrayerDone,
                    onClick: {
                        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                        withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                            isPrayerDone.toggle()
                        }
                    }
                )
                .frame(maxWidth: .infinity)

                JourneyBadgeView(
                    label: languageManager.localize("journey_badge_quran"),
                    isCompleted: isQuranDone,
                    onClick: {
                        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                        withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                            isQuranDone.toggle()
                        }
                    }
                )
                .frame(maxWidth: .infinity)

                JourneyBadgeView(
                    label: languageManager.localize("journey_badge_dhikr"),
                    isCompleted: isDhikrDone,
                    onClick: {
                        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                        withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                            isDhikrDone.toggle()
                        }
                    }
                )
                .frame(maxWidth: .infinity)

                JourneyBadgeView(
                    label: languageManager.localize("journey_badge_sunnah"),
                    isCompleted: isSunnahDone,
                    onClick: {
                        UIImpactFeedbackGenerator(style: .medium).impactOccurred()
                        withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                            isSunnahDone.toggle()
                        }
                    }
                )
                .frame(maxWidth: .infinity)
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
        .onAppear {
            isPrayerDone = viewModel.state.completedPrayers.count >= 5
        }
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
        case .german: return "\"Und diene deinem Herrn, bis dir die Gewissheit kommt.\""
        case .turkish: return "\"Ve sana kesin olan (ölüm) gelinceye kadar Rabbine ibadet et.\""
        case .french: return "\"Et adore ton Seigneur jusqu'à ce que te vienne la certitude.\""
        case .japanese: return "「確実なこと（死）が訪れるまで、主に仕えなさい。」"
        case .korean: return "\"확실한 것(죽음)이 너에게 올 때까지 너의 주님을 경배하라.\""
        case .portuguese: return "\"E adore o seu Senhor até que te chegue a certeza.\""
        }
    }

    static func reference(for language: AppLanguage) -> String {
        switch language {
        case .indonesian, .malay: return "Al-Hijr 15:99"
        case .german: return "Sure Al-Hidschr 15:99"
        case .turkish: return "Hicr 15:99"
        case .french: return "Al-Hijr 15:99"
        case .japanese: return "アル＝ヒジュル 15:99"
        case .korean: return "알히즈르 15:99"
        case .portuguese: return "Al-Hijr 15:99"
        case .english: return "Al-Hijr 15:99"
        }
    }
}
