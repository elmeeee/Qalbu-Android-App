//
//  ChapterAyahCard.swift
//  Saat
//
//  One ayah in the continuous reader. Arabic is rendered at its native size; the
//  card grows with the content instead of shrinking the text to fit a page.
//

import SwiftUI

struct ChapterAyahCard: View {
    let verse: RandomAyahPayload
    let showTranslation: Bool
    let showTransliteration: Bool
    let showTajweed: Bool
    let isMemorizationMode: Bool
    let isRevealed: Bool
    let isPlaying: Bool
    let fontScale: Double
    let onPlay: () -> Void
    let onMore: () -> Void
    let onReveal: () -> Void
    let onTajweedTap: (TajweedType) -> Void

    private var hasAudio: Bool {
        verse.audio?.url?.isEmpty == false
    }

    private var isHidden: Bool {
        isMemorizationMode && isRevealed == false
    }

    private var arabicText: AttributedString {
        TajweedArabicText.make(
            verse: verse,
            showTajweed: showTajweed,
            fontSize: CGFloat(28 * fontScale)
        )
    }

    private var translationText: String? {
        guard showTranslation,
              let text = verse.translations?.first?.text,
              text.isEmpty == false else { return nil }
        return text.strippingHTMLToPlainText()
    }

    private var latinText: String? {
        guard showTransliteration,
              let text = verse.transliteration,
              text.isEmpty == false else { return nil }
        return text
    }

    private var showsBismillah: Bool {
        verse.resolvedVerseNumber == 1 && verse.chapterNumber != 1 && verse.chapterNumber != 9
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            header

            VStack(spacing: 14) {
                if showsBismillah {
                    Text("﷽")
                        .font(.system(size: CGFloat(30 * fontScale)))
                        .foregroundStyle(Color.Token.deepEmerald)
                        .frame(maxWidth: .infinity)
                        .padding(.bottom, 2)
                }

                Text(arabicText)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
                    .environment(\.layoutDirection, .rightToLeft)
                    .environment(\.openURL, OpenURLAction { url in
                        guard let type = TajweedArabicText.tajweedType(from: url), showTajweed else {
                            return .discarded
                        }
                        onTajweedTap(type)
                        return .handled
                    })
                    .accessibilityLabel(verse.spokenAccessibilitySummary(includeTranslation: showTranslation))

                if let latinText {
                    Text(transliteration(latinText))
                        .font(.system(size: CGFloat(15 * fontScale), weight: .medium, design: .serif))
                        .foregroundStyle(Color.Token.slate500)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity)
                }

                if let translationText {
                    Text(translationText)
                        .font(.system(size: CGFloat(17 * fontScale)))
                        .lineSpacing(6)
                        .foregroundStyle(Color.Token.slate800)
                        .multilineTextAlignment(.leading)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
            .blur(radius: isHidden ? 14 : 0)
            .overlay {
                if isHidden {
                    revealPill
                }
            }
            .contentShape(Rectangle())
            .onTapGesture {
                guard isHidden else { return }
                onReveal()
            }
        }
        .padding(20)
        .background(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .fill(isPlaying ? Color.Token.emeraldRich.opacity(0.06) : Color.white)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .strokeBorder(
                    isPlaying ? Color.Token.emeraldRich.opacity(0.55) : Color(hex: "#ECE7DE"),
                    lineWidth: isPlaying ? 1.5 : 0.5
                )
        )
        .shadow(color: Color.black.opacity(0.04), radius: 10, y: 4)
        .animation(.easeOut(duration: 0.2), value: isPlaying)
        .accessibilityElement(children: .contain)
    }

    private var header: some View {
        HStack(spacing: 12) {
            AyahNumberMedallion(number: verse.resolvedVerseNumber)

            Spacer(minLength: 0)

            if hasAudio {
                Button(action: onPlay) {
                    Image(systemName: isPlaying ? "pause.fill" : "play.fill")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(width: 36, height: 36)
                        .background(Circle().fill(Color.Token.deepEmerald))
                }
                .buttonStyle(.plain)
                .accessibilityLabel(isPlaying ? "Pause ayah recitation" : "Play ayah recitation")
            }

            Button(action: onMore) {
                Image(systemName: "ellipsis")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(Color.Token.slate500)
                    .frame(width: 36, height: 36)
                    .background(Circle().fill(Color.Token.lightGrey))
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Ayah options")
        }
    }

    private var revealPill: some View {
        Button(action: onReveal) {
            HStack(spacing: 6) {
                Image(systemName: "eye.slash.fill")
                    .font(.system(size: 12))
                Text(AppLanguageManager.shared.currentLanguage == .english ? "Tap to reveal" : "Ketuk untuk melihat")
                    .font(.caption.weight(.bold))
            }
            .foregroundStyle(Color.Token.deepEmerald)
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(Capsule().fill(Color.white.opacity(0.92)))
            .overlay(Capsule().stroke(Color.Token.emeraldRich.opacity(0.2), lineWidth: 1))
        }
        .buttonStyle(.plain)
    }

    private func transliteration(_ latin: String) -> AttributedString {
        if let parsed = try? AttributedString(markdown: latin.htmlToMarkdown()) {
            return parsed
        }
        return AttributedString(latin.strippingHTMLToPlainText())
    }
}

/// Ayah number shown as a small emerald medallion with a gold ring.
private struct AyahNumberMedallion: View {
    let number: Int?

    var body: some View {
        Text(number.map { "\($0)" } ?? "")
            .font(.system(size: 13, weight: .bold, design: .rounded))
            .monospacedDigit()
            .foregroundStyle(Color.Token.deepEmerald)
            .frame(minWidth: 34, minHeight: 34)
            .padding(.horizontal, 2)
            .background(Circle().fill(Color.Token.deepEmerald.opacity(0.08)))
            .overlay(Circle().stroke(Color(hex: 0xFFD4A017).opacity(0.7), lineWidth: 1.2))
    }
}
