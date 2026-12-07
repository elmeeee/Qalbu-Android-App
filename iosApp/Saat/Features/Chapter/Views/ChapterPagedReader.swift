//
//  ChapterPagedReader.swift
//  Saat
//
//  "Per ayah (book page)" reading style, matching Android's PAGER mode. Each page is one
//  ayah (plus the surah header on the first page). Page position is kept in sync with
//  ChapterReaderCoordinator.scrollPosition, so tracking, audio follow and load-more work
//  the same as in the continuous reader.
//

import SwiftUI

struct ChapterPagedReader: View {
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

    @State private var page = 0
    @State private var revealedVerseIDs: Set<String> = []
    @State private var selectedTajweedRule: TajweedType?

    /// Page 0 is the surah header when a surah is open; then one page per ayah.
    private var introOffset: Int { chapter == nil ? 0 : 1 }
    private var pageCount: Int { vm.verses.count + introOffset }

    var body: some View {
        BookPageCurlPager(
            pageCount: max(pageCount, 1),
            currentPage: $page,
            onPageChanged: { index in
                if let target = identity(forPage: index) {
                    coordinator.scrollPosition = target
                }
            }
        ) { index in
            pageContent(index)
        }
        .background(ChapterReaderPalette.paper.ignoresSafeArea())
        .onAppear(perform: syncPageToCoordinator)
        .onChange(of: coordinator.scrollPosition) { _, _ in
            syncPageToCoordinator()
        }
        .sheet(item: $selectedTajweedRule) { rule in
            TajweedInfoSheet(rule: rule)
                .presentationDetents([.medium])
        }
    }

    @ViewBuilder
    private func pageContent(_ index: Int) -> some View {
        if chapter != nil, index == 0, let chapter {
            ScrollView {
                ChapterIntroPage(
                    chapter: chapter,
                    isPreparingPlayAll: vm.isPreparingPlayAll,
                    onPlayAll: onPlayAll
                )
                .padding(.horizontal, 16)
                .padding(.top, chromeInsets.top)
                .padding(.bottom, chromeInsets.bottom)
            }
            .scrollIndicators(.hidden)
        } else if let verse = verse(forPage: index) {
            ScrollView {
                ChapterAyahCard(
                    verse: verse,
                    showTranslation: showTranslation,
                    showTransliteration: showTransliteration,
                    showTajweed: showTajweed,
                    isMemorizationMode: isMemorizationMode,
                    isRevealed: revealedVerseIDs.contains(verse.listIdentity),
                    isPlaying: isVersePlaying(verse),
                    fontScale: fontScale,
                    onPlay: { coordinator.handleTap(for: verse, vm: vm) },
                    onMore: {
                        coordinator.scrollPosition = verse.listIdentity
                        onMore()
                    },
                    onReveal: {
                        withAnimation(.easeOut(duration: 0.25)) {
                            _ = revealedVerseIDs.insert(verse.listIdentity)
                        }
                    },
                    onTajweedTap: { selectedTajweedRule = $0 }
                )
                .padding(.horizontal, 16)
                .padding(.top, chromeInsets.top)
                .padding(.bottom, chromeInsets.bottom)
                .frame(maxWidth: 680)
                .frame(maxWidth: .infinity)
            }
            .scrollIndicators(.hidden)
        } else {
            Color.clear
        }
    }

    private func verse(forPage index: Int) -> RandomAyahPayload? {
        let verseIndex = index - introOffset
        guard vm.verses.indices.contains(verseIndex) else { return nil }
        return vm.verses[verseIndex]
    }

    private func identity(forPage index: Int) -> String? {
        if chapter != nil, index == 0 { return ChapterReaderCoordinator.ScrollID.intro }
        return verse(forPage: index)?.listIdentity
    }

    /// Moves the pager to the page that matches the coordinator's current position.
    private func syncPageToCoordinator() {
        let target: Int
        if let position = coordinator.scrollPosition,
           position != ChapterReaderCoordinator.ScrollID.intro,
           let verseIndex = vm.verses.firstIndex(where: { $0.listIdentity == position }) {
            target = verseIndex + introOffset
        } else {
            target = 0
        }
        if target != page, (0..<max(pageCount, 1)).contains(target) {
            page = target
        }
    }
}
