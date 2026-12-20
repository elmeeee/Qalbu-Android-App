import SwiftUI

struct EncyclopediaTopic: Codable, Identifiable {
    let id: String
    let categoryId: String?
    let title: String
    let titleEn: String?
    let titleMs: String?
    let titleDe: String?
    let titleTr: String?
    let titleFr: String?
    let titleJa: String?
    let titleKo: String?
    let titlePt: String?
    let titleAr: String?
    let subtitle: String?
    let subtitleEn: String?
    let subtitleMs: String?
    let subtitleDe: String?
    let subtitleTr: String?
    let subtitleFr: String?
    let subtitleJa: String?
    let subtitleKo: String?
    let subtitlePt: String?
    let icon: String?
    let readTimeMinutes: Int?
    let summary: String?
    let summaryEn: String?
    let summaryMs: String?
    let summaryDe: String?
    let summaryTr: String?
    let summaryFr: String?
    let summaryJa: String?
    let summaryKo: String?
    let summaryPt: String?
    let shortDescription: String?
    let shortDescriptionEn: String?
    let shortDescriptionMs: String?
    let shortDescriptionDe: String?
    let shortDescriptionTr: String?
    let shortDescriptionFr: String?
    let shortDescriptionJa: String?
    let shortDescriptionKo: String?
    let shortDescriptionPt: String?
    let content: String?
    let contentEn: String?
    let contentMs: String?
    let contentDe: String?
    let contentTr: String?
    let contentFr: String?
    let contentJa: String?
    let contentKo: String?
    let contentPt: String?
    let quranReferences: [EncyclopediaQuranRef]?

    private func firstText(_ values: String?...) -> String {
        values.compactMap { $0 }.first {
            !$0.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        } ?? ""
    }

    func localizedTitle(lang: String) -> String {
        switch lang {
        case "en": return firstText(titleEn, title)
        case "ms": return firstText(titleMs, title)
        case "de": return firstText(titleDe, titleEn, title)
        case "tr": return firstText(titleTr, titleEn, title)
        case "fr": return firstText(titleFr, titleEn, title)
        case "ja": return firstText(titleJa, titleEn, title)
        case "ko": return firstText(titleKo, titleEn, title)
        case "pt": return firstText(titlePt, titleEn, title)
        default: return title
        }
    }

    func localizedSubtitle(lang: String) -> String {
        switch lang {
        case "en": return subtitleEn ?? subtitle ?? titleAr ?? ""
        case "ms": return subtitleMs ?? subtitle ?? titleAr ?? ""
        case "de": return subtitleDe ?? subtitleEn ?? subtitle ?? titleAr ?? ""
        case "tr": return subtitleTr ?? subtitleEn ?? subtitle ?? titleAr ?? ""
        case "fr": return subtitleFr ?? subtitleEn ?? subtitle ?? titleAr ?? ""
        case "ja": return subtitleJa ?? subtitleEn ?? subtitle ?? titleAr ?? ""
        case "ko": return subtitleKo ?? subtitleEn ?? subtitle ?? titleAr ?? ""
        case "pt": return subtitlePt ?? subtitleEn ?? subtitle ?? titleAr ?? ""
        default: return subtitle ?? titleAr ?? ""
        }
    }

    func localizedSummary(lang: String) -> String {
        switch lang {
        case "en": return summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        case "ms": return summaryMs ?? shortDescriptionMs ?? summary ?? shortDescription ?? ""
        case "de": return summaryDe ?? shortDescriptionDe ?? summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        case "tr": return summaryTr ?? shortDescriptionTr ?? summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        case "fr": return summaryFr ?? shortDescriptionFr ?? summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        case "ja": return summaryJa ?? shortDescriptionJa ?? summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        case "ko": return summaryKo ?? shortDescriptionKo ?? summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        case "pt": return summaryPt ?? shortDescriptionPt ?? summaryEn ?? shortDescriptionEn ?? summary ?? shortDescription ?? ""
        default: return summary ?? shortDescription ?? ""
        }
    }

    func localizedContent(lang: String) -> String {
        switch lang {
        case "en": return contentEn ?? content ?? ""
        case "ms": return contentMs ?? content ?? ""
        case "de": return contentDe ?? contentEn ?? content ?? ""
        case "tr": return contentTr ?? contentEn ?? content ?? ""
        case "fr": return contentFr ?? contentEn ?? content ?? ""
        case "ja": return contentJa ?? contentEn ?? content ?? ""
        case "ko": return contentKo ?? contentEn ?? content ?? ""
        case "pt": return contentPt ?? contentEn ?? content ?? ""
        default: return content ?? ""
        }
    }
}

struct EncyclopediaQuranRef: Codable, Identifiable {
    var id: String { "\(surahNumber ?? 0)_\(ayahRange ?? "")" }
    let surahNumber: Int?
    let surahName: String?
    let surahNameEn: String?
    let surahNameMs: String?
    let ayahRange: String?
    let verseTextAr: String?
    let verseTextTranslation: String?
    let verseTextTranslationEn: String?
    let verseTextTranslationMs: String?

    func localizedSurah(lang: String) -> String {
        switch lang {
        case "en": return surahNameEn ?? surahName ?? ""
        case "ms": return surahNameMs ?? surahName ?? ""
        default: return surahName ?? ""
        }
    }

    func localizedTranslation(lang: String) -> String {
        switch lang {
        case "en": return verseTextTranslationEn ?? verseTextTranslation ?? ""
        case "ms": return verseTextTranslationMs ?? verseTextTranslation ?? ""
        default: return verseTextTranslation ?? ""
        }
    }
}

struct GlossaryTerm: Codable, Identifiable {
    let id: String
    let term: String
    let termAr: String?
    let definition: String
    let definitionEn: String?
    let definitionMs: String?
    let definitionDe: String?
    let definitionTr: String?
    let definitionFr: String?
    let definitionJa: String?
    let definitionKo: String?
    let definitionPt: String?

    func localizedDefinition(lang: String) -> String {
        switch lang {
        case "en": return definitionEn ?? definition
        case "ms": return definitionMs ?? definition
        case "de": return definitionDe ?? definitionEn ?? definition
        case "tr": return definitionTr ?? definitionEn ?? definition
        case "fr": return definitionFr ?? definitionEn ?? definition
        case "ja": return definitionJa ?? definitionEn ?? definition
        case "ko": return definitionKo ?? definitionEn ?? definition
        case "pt": return definitionPt ?? definitionEn ?? definition
        default: return definition
        }
    }
}

struct EncyclopediaGuideView: View {
    @ObservedObject private var languageManager = AppLanguageManager.shared
    @Environment(\.dismiss) private var dismiss

    @State private var topics: [EncyclopediaTopic] = []
    @State private var glossary: [GlossaryTerm] = []
    @State private var selectedTab = 0
    @State private var searchText = ""

    var lang: String { languageManager.currentLanguage.rawValue }

    var filteredTopics: [EncyclopediaTopic] {
        if searchText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            return topics
        }
        let q = searchText.lowercased()
        return topics.filter {
            $0.localizedTitle(lang: lang).lowercased().contains(q)
                || $0.localizedSubtitle(lang: lang).lowercased().contains(q)
                || $0.localizedSummary(lang: lang).lowercased().contains(q)
        }
    }

    var filteredGlossary: [GlossaryTerm] {
        if searchText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            return glossary
        }
        let q = searchText.lowercased()
        return glossary.filter {
            $0.term.lowercased().contains(q) || ($0.termAr?.contains(q) ?? false)
                || $0.localizedDefinition(lang: lang).lowercased().contains(q)
        }
    }

    var body: some View {
        ZStack {
            Color(UIColor.systemGroupedBackground)
                .ignoresSafeArea()

            VStack(spacing: 0) {
                // Header Banner
                ZStack(alignment: .bottomLeading) {
                    if let bgImage = UIImage(named: "bg_worship_header") {
                        Image(uiImage: bgImage)
                            .resizable()
                            .aspectRatio(contentMode: .fill)
                            .frame(height: 120)
                            .clipped()
                    } else {
                        LinearGradient(
                            colors: [Color(hex: "1B3B2B"), Color(hex: "2D5A43")],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                        .frame(height: 120)
                    }

                    LinearGradient(
                        colors: [Color.black.opacity(0.6), Color.clear],
                        startPoint: .bottom,
                        endPoint: .top
                    )
                    .frame(height: 120)

                    VStack(alignment: .leading, spacing: 4) {
                        Text(languageManager.localize("tool_encyclopedia_title"))
                            .font(.title2.weight(.bold))
                            .foregroundColor(.white)

                        Text(languageManager.localize("tool_encyclopedia_desc"))
                            .font(.caption)
                            .foregroundColor(.white.opacity(0.85))
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 14)
                }

                // Segmented Tab Picker
                Picker("", selection: $selectedTab) {
                    Text(languageManager.localize("encyclopedia_topics_tab")).tag(0)
                    Text(languageManager.localize("encyclopedia_glossary_tab")).tag(1)
                }
                .pickerStyle(.segmented)
                .padding(.horizontal, 16)
                .padding(.vertical, 10)

                // Search Bar
                HStack {
                    Image(systemName: "magnifyingglass")
                        .foregroundColor(.secondary)
                    TextField(languageManager.localize("search_placeholder"), text: $searchText)
                        .textFieldStyle(.plain)
                    if !searchText.isEmpty {
                        Button {
                            searchText = ""
                        } label: {
                            Image(systemName: "xmark.circle.fill")
                                .foregroundColor(.secondary)
                        }
                    }
                }
                .padding(10)
                .background(Color(UIColor.secondarySystemGroupedBackground))
                .cornerRadius(10)
                .padding(.horizontal, 16)
                .padding(.bottom, 8)

                // Content List — NavigationLink to full-screen detail (matches Android)
                if selectedTab == 0 {
                    ScrollView {
                        LazyVStack(spacing: 12) {
                            ForEach(filteredTopics) { topic in
                                NavigationLink {
                                    EncyclopediaTopicDetailView(topic: topic)
                                } label: {
                                    topicRow(topic)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                    }
                } else {
                    ScrollView {
                        LazyVStack(spacing: 10) {
                            ForEach(filteredGlossary) { term in
                                glossaryRow(term)
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                    }
                }
            }
        }
        .navigationTitle(languageManager.localize("tool_encyclopedia"))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
        .onAppear {
            loadEncyclopediaData()
        }
    }

    // MARK: - Subviews
    private func topicRow(_ topic: EncyclopediaTopic) -> some View {
        HStack(alignment: .top, spacing: 14) {
            ZStack {
                Circle()
                    .fill(Color(hex: "2D5A43").opacity(0.12))
                    .frame(width: 44, height: 44)

                Image(systemName: "book.pages.fill")
                    .foregroundColor(Color(hex: "2D5A43"))
                    .font(.system(size: 18))
            }

            VStack(alignment: .leading, spacing: 4) {
                HStack {
                    Text(topic.localizedTitle(lang: lang))
                        .font(.headline)
                        .foregroundColor(.primary)
                    Spacer()
                    if let readTime = topic.readTimeMinutes {
                        Text("\(readTime) min")
                            .font(.caption2.weight(.medium))
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color(UIColor.systemGray5))
                            .cornerRadius(4)
                    }
                }

                if !topic.localizedSubtitle(lang: lang).isEmpty {
                    Text(topic.localizedSubtitle(lang: lang))
                        .font(.caption)
                        .foregroundColor(.secondary)
                }

                Text(topic.localizedSummary(lang: lang))
                    .font(.caption)
                    .foregroundColor(.secondary)
                    .lineLimit(2)
                    .padding(.top, 2)
            }

            Image(systemName: "chevron.right")
                .font(.system(size: 12, weight: .semibold))
                .foregroundColor(Color(hex: "#C7C7CC"))
        }
        .padding(14)
        .background(Color(UIColor.secondarySystemGroupedBackground))
        .cornerRadius(14)
    }

    private func glossaryRow(_ term: GlossaryTerm) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(term.term)
                    .font(.headline)
                    .foregroundColor(Color(hex: "2D5A43"))

                Spacer()

                if let ar = term.termAr {
                    Text(ar)
                        .font(.custom("Amiri-Bold", size: 18))
                        .foregroundColor(.primary)
                }
            }

            Text(term.localizedDefinition(lang: lang))
                .font(.subheadline)
                .foregroundColor(.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(14)
        .background(Color(UIColor.secondarySystemGroupedBackground))
        .cornerRadius(12)
    }

    // MARK: - Data Loader
    private func loadEncyclopediaData() {
        if let topicsURL = Bundle.main.url(forResource: "topics", withExtension: "json")
            ?? Bundle.main.url(
                forResource: "topics", withExtension: "json", subdirectory: "encyclopedia")
        {
            if let data = try? Data(contentsOf: topicsURL),
                let decoded = try? JSONDecoder().decode([EncyclopediaTopic].self, from: data)
            {
                self.topics = decoded
            }
        }

        if let glossaryURL = Bundle.main.url(
            forResource: "encyclopedia_glossary", withExtension: "json")
            ?? Bundle.main.url(
                forResource: "encyclopedia_glossary", withExtension: "json",
                subdirectory: "encyclopedia")
        {
            if let data = try? Data(contentsOf: glossaryURL),
                let decoded = try? JSONDecoder().decode([GlossaryTerm].self, from: data)
            {
                self.glossary = decoded
            }
        }
    }
}

// MARK: - Full-Screen Topic Detail View (Matches Android EncyclopediaDetailScreen)
struct EncyclopediaTopicDetailView: View {
    let topic: EncyclopediaTopic
    @ObservedObject private var languageManager = AppLanguageManager.shared

    private var lang: String { languageManager.currentLanguage.rawValue }

    var body: some View {
        ZStack {
            Color(hex: "#F9F7F2").ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    // Title Header Card (matches Android)
                    VStack(alignment: .leading, spacing: 6) {
                        Text(topic.localizedTitle(lang: lang))
                            .font(.system(size: 22, weight: .bold))
                            .foregroundColor(Color(hex: "#085E43"))

                        if !topic.localizedSubtitle(lang: lang).isEmpty {
                            Text(topic.localizedSubtitle(lang: lang))
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundColor(Color(hex: "#D4AF37"))
                        }

                        if !topic.localizedSummary(lang: lang).isEmpty {
                            Text(topic.localizedSummary(lang: lang))
                                .font(.system(size: 14))
                                .foregroundColor(Color(hex: "#64748B"))
                                .lineSpacing(4)
                                .padding(.top, 4)
                        }
                    }
                    .padding(20)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color.white)
                    .cornerRadius(16)
                    .shadow(color: .black.opacity(0.04), radius: 4, x: 0, y: 2)

                    // Qur'an References Section
                    if let refs = topic.quranReferences, !refs.isEmpty {
                        Text(languageManager.localize("quran_references_title"))
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(Color(hex: "#085E43"))
                            .padding(.horizontal, 4)

                        ForEach(refs) { ref in
                            VStack(alignment: .leading, spacing: 10) {
                                Text("\(ref.localizedSurah(lang: lang)) : \(ref.ayahRange ?? "")")
                                    .font(.system(size: 15, weight: .bold))
                                    .foregroundColor(Color(hex: "#D4AF37"))

                                if let ar = ref.verseTextAr, !ar.isEmpty {
                                    Text(ar)
                                        .font(.custom("Amiri-Bold", size: 20))
                                        .multilineTextAlignment(.trailing)
                                        .foregroundColor(.primary)
                                        .lineSpacing(8)
                                        .frame(maxWidth: .infinity, alignment: .trailing)
                                }

                                EncyclopediaVerseTranslation(ref: ref, language: languageManager.currentLanguage)
                            }
                            .padding(16)
                            .background(Color.white)
                            .cornerRadius(16)
                            .shadow(color: .black.opacity(0.04), radius: 4, x: 0, y: 2)
                        }
                    }

                    // Content Reader Body (matches Android)
                    VStack(alignment: .leading, spacing: 0) {
                        Text(topic.localizedContent(lang: lang))
                            .font(.system(size: 15))
                            .foregroundColor(Color(hex: "#1E293B"))
                            .lineSpacing(6)
                    }
                    .padding(20)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color.white)
                    .cornerRadius(16)
                    .shadow(color: .black.opacity(0.02), radius: 4, x: 0, y: 1)
                }
                .padding(20)
                .padding(.bottom, 40)
            }
        }
        .navigationTitle(topic.localizedTitle(lang: lang))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(.hidden, for: .tabBar)
    }
}

private struct EncyclopediaVerseTranslation: View {
    let ref: EncyclopediaQuranRef
    let language: AppLanguage
    @State private var translation: String?
    @State private var failed = false
    @State private var attempt = 0

    var body: some View {
        Group {
            if let translation {
                Text(translation)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            } else if failed {
                VStack(alignment: .leading) {
                    Text(AppCopy.t("verses_load_failed"))
                    Button(AppCopy.t("retry")) { attempt += 1 }
                }
                .font(.footnote)
            } else {
                ProgressView()
            }
        }
        .task(id: "\(language.rawValue)-\(attempt)") {
            translation = nil
            failed = false
            let numbers = (ref.ayahRange ?? "").split(separator: "-").compactMap { Int($0) }
            guard let start = numbers.first, let end = numbers.last,
                  let surah = ref.surahNumber, start > 0, end >= start, end - start < 286 else {
                failed = true
                return
            }
            do {
                let verses = try await LocalQuranDataSource().getVersesByRange(
                    chapterNumber: surah, startAyah: start, endAyah: end,
                    translationId: QuranTranslationCatalog.translationId(for: language)
                )
                let texts = verses.compactMap { $0.translations?.first?.text }.filter { !$0.isEmpty }
                guard texts.count == end - start + 1 else { failed = true; return }
                translation = texts.joined(separator: "\n")
            } catch {
                if !Task.isCancelled { failed = true }
            }
        }
    }
}
