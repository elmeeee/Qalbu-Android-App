//
//  ChapterContinuousReader.swift
//  Saat
//
//  Continuous (scroll) reader, matching the Android SCROLL reading style. Replaces
//  the page-curl pager, which shrank each ayah to fit one screen.
//

import SwiftUI

enum ChapterReaderPalette {
    /// Warm paper tone shared with the chapter list.
    static let paper = Color(hex: "#F9F7F2")
}

struct ChapterContinuousReader: View {
    @Bindable var vm: ChapterVersesViewModel
    @Bindable var coordinator: ChapterReaderCoordinator

    let chapter: QuranChapter?
    let chromeInsets: ChapterReaderChromeInsets
    let showTranslation: Bool
    let showTransliteration: Bool
    let showTajweed: Bool
    let isMemorizationMode: Bool
    let fontScale: Double
    let isVersePlaying: (RandomAyahPayload) -> Bool
    let onMore: () -> Void
    let onPlayAll: () -> Void

    @State private var selectedTajweedRule: TajweedType?
    @State private var revealedVerseIDs: Set<String> = []

    var body: some View {
        ScrollView {
            LazyVStack(spacing: 14) {
                if let chapter {
                    ChapterIntroPage(
                        chapter: chapter,
                        isPreparingPlayAll: vm.isPreparingPlayAll,
                        onPlayAll: onPlayAll
                    )
                    .id(ChapterReaderCoordinator.ScrollID.intro)
                    .padding(.bottom, 6)
                }

                ForEach(vm.verses, id: \.listIdentity) { verse in
                    ChapterAyahCard(
                        verse: verse,
                        showTranslation: showTranslation,
                        showTransliteration: showTransliteration,
                        showTajweed: showTajweed,
                        isMemorizationMode: isMemorizationMode,
                        isRevealed: revealedVerseIDs.contains(verse.listIdentity),
                        isPlaying: isVersePlaying(verse),
                        fontScale: fontScale,
                        onPlay: {
                            coordinator.handleTap(for: verse, vm: vm)
                        },
                        onMore: {
                            coordinator.scrollPosition = verse.listIdentity
                            onMore()
                        },
                        onReveal: {
                            withAnimation(.easeOut(duration: 0.25)) {
                                revealedVerseIDs.insert(verse.listIdentity)
                            }
                        },
                        onTajweedTap: { rule in
                            selectedTajweedRule = rule
                        }
                    )
                    .id(verse.listIdentity)
                }

                if vm.isLoadingMore {
                    ProgressView()
                        .tint(Color.Token.deepEmerald)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 24)
                }
            }
            .scrollTargetLayout()
            .frame(maxWidth: 680)
            .frame(maxWidth: .infinity)
            .padding(.horizontal, 16)
        }
        .scrollPosition(id: $coordinator.scrollPosition, anchor: .top)
        .scrollIndicators(.hidden)
        .contentMargins(.top, chromeInsets.top, for: .scrollContent)
        .contentMargins(.bottom, chromeInsets.bottom, for: .scrollContent)
        .background(ChapterReaderPalette.paper.ignoresSafeArea())
        .sheet(item: $selectedTajweedRule) { rule in
            TajweedInfoSheet(rule: rule)
                .presentationDetents([.medium])
        }
    }
}
