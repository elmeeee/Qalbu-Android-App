//
//  ChapterIntroPage.swift
//  Saat
//
//  Surah header shown at the top of the continuous reader. Compact card, not a
//  full-screen cover: the ayat follow directly beneath it.
//

import SwiftUI

struct ChapterIntroPage: View {
    @ObservedObject private var languageManager = AppLanguageManager.shared

    let chapter: QuranChapter
    let isPreparingPlayAll: Bool
    let onPlayAll: () -> Void

    var body: some View {
        VStack(spacing: 14) {
            HStack(spacing: 8) {
                Text(languageManager.localizeFormatted("surah_number", chapter.id))
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(Color(hex: 0xFFD4A017))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 5)
                    .background(Capsule().fill(Color.white.opacity(0.08)))

                ChapterRevelationBadge(chapter: chapter, isOnDark: true)

                if let countLabel = chapter.versesCountLabel {
                    Text(countLabel)
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(.white.opacity(0.75))
                }
                Spacer(minLength: 0)
            }

            if let arabic = chapter.nameArabic, arabic.isEmpty == false {
                Text(arabic)
                    .font(SaatTypography.quranArabic(size: 36))
                    .foregroundStyle(.white)
                    .environment(\.layoutDirection, .rightToLeft)
                    .frame(maxWidth: .infinity)
            }

            VStack(spacing: 4) {
                Text(chapter.displayComplexName)
                    .font(.system(size: 22, weight: .bold))
                    .foregroundStyle(.white)
                if chapter.displayTranslatedName.isEmpty == false {
                    Text(chapter.displayTranslatedName)
                        .font(.system(size: 14, weight: .medium, design: .serif))
                        .italic()
                        .foregroundStyle(Color(hex: 0xFFE9C46A).opacity(0.9))
                }
            }

            if chapter.id != 9 {
                Text("\u{FDFD}")
                    .font(.system(size: 26))
                    .foregroundStyle(Color(hex: 0xFFD4A017))
                    .padding(.top, 2)
            }

            Button(action: onPlayAll) {
                HStack(spacing: 8) {
                    if isPreparingPlayAll {
                        ProgressView()
                            .tint(Color.Token.deepEmerald)
                            .controlSize(.small)
                    } else {
                        Image(systemName: "play.fill")
                            .font(.system(size: 12, weight: .bold))
                    }
                    Text(languageManager.localize("play"))
                        .font(.system(size: 14, weight: .bold))
                }
                .foregroundStyle(Color.Token.deepEmerald)
                .padding(.horizontal, 22)
                .padding(.vertical, 10)
                .background(Capsule().fill(Color(hex: 0xFFE9C46A)))
            }
            .buttonStyle(.plain)
            .disabled(isPreparingPlayAll)
            .padding(.top, 4)
        }
        .padding(.horizontal, 22)
        .padding(.vertical, 24)
        .frame(maxWidth: .infinity)
        .background(
            LinearGradient(
                colors: [Color(hex: 0xFF0B4D3B), Color(hex: 0xFF064E3B), Color(hex: 0xFF022C22)],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            ),
            in: RoundedRectangle(cornerRadius: 28, style: .continuous)
        )
        .shadow(color: Color.Token.deepEmerald.opacity(0.25), radius: 18, y: 10)
    }
}
