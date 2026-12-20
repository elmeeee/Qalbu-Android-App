//
//  LocalizedContentTests.swift
//  SaatTests
//

import Foundation
import Testing
@testable import Saat

@MainActor
struct LocalizedContentTests {

    @Test func prayerNotesResolveLocalizedMapsAndLegacyStrings() throws {
        let data = Data(#"{"notes":{"id":"Catatan","de":"Notiz"},"fawaid":"Sumber"}"#.utf8)
        let item = try JSONDecoder().decode(DoaItem.self, from: data).localized(.german)
        #expect(item.notes == "Notiz")
        #expect(item.fawaid == "Sumber")
    }

    @Test func prayerNotesSkipBlankTranslations() throws {
        let data = Data(#"{"notes":{"de":"","en":"Note"}}"#.utf8)
        let item = try JSONDecoder().decode(DhikrContentItem.self, from: data).localized(.german)
        #expect(item.notes == "Note")
    }

    private func isolatedDefaults(_ name: String) -> UserDefaults {
        let defaults = UserDefaults(suiteName: name)!
        defaults.removePersistentDomain(forName: name)
        return defaults
    }

    @Test func translationFollowsAppLanguageWhenLanguageDiffers() {
        let defaults = isolatedDefaults("ReconcileTranslationTests.switch")
        defaults.set(33, forKey: ChapterReaderPreferences.translationIdKey)

        ChapterReaderPreferences.reconcileTranslation(for: .english, defaults: defaults)

        #expect(defaults.integer(forKey: ChapterReaderPreferences.translationIdKey) == 2)
        #expect(defaults.string(forKey: ChapterReaderPreferences.translationNameKey) == "Sahih International")
    }

    @Test func savedTranslationKeptWhenLanguageMatches() {
        let defaults = isolatedDefaults("ReconcileTranslationTests.match")
        defaults.set(5, forKey: ChapterReaderPreferences.translationIdKey)

        ChapterReaderPreferences.reconcileTranslation(for: .german, defaults: defaults)

        #expect(defaults.integer(forKey: ChapterReaderPreferences.translationIdKey) == 5)
    }

    @Test func kemenagIdsCountAsIndonesian() {
        let defaults = isolatedDefaults("ReconcileTranslationTests.kemenag")
        defaults.set(33, forKey: ChapterReaderPreferences.translationIdKey)

        ChapterReaderPreferences.reconcileTranslation(for: .indonesian, defaults: defaults)

        #expect(defaults.integer(forKey: ChapterReaderPreferences.translationIdKey) == 33)
    }

    @Test func doaItemDecodesPerLanguageTitleAndResolvesLanguage() throws {
        let json = """
        {
          "id": "1",
          "title": { "id": "Doa Sebelum Makan", "ms": "Doa Sebelum Makan", "en": "Before Eating" },
          "translation": { "id": "Dengan nama Allah", "ms": "Dengan nama Allah", "en": "In the name of Allah" },
          "arabic": "بِسْمِ اللَّهِ",
          "notes": "Dibaca sebelum makan."
        }
        """.data(using: .utf8)!
        let item = try JSONDecoder().decode(DoaItem.self, from: json)

        #expect(item.localized(.english).title == "Before Eating")
        #expect(item.localized(.indonesian).title == "Doa Sebelum Makan")
        #expect(item.localized(.german).translation == "In the name of Allah")
        #expect(item.localized(.indonesian).translation == "Dengan nama Allah")
    }

    @Test func dhikrBundleTitleUsesOwnNamesOnlyForIndonesianAndMalay() {
        let bundle = DhikrBundle(
            title: "Zikir Pagi",
            category: "morning-dhikir",
            compiledBy: nil,
            content: nil
        )
        #expect(bundle.localized(.indonesian).title == "Zikir Pagi")
        #expect(bundle.localized(.malay).title == "Zikir Pagi")
        #expect(bundle.localized(.english).title == "Morning Dhikr")
        #expect(bundle.localized(.japanese).title == "Morning Dhikr")
    }

    @Test func bundledDoaAssetsLoadAndLocalize() async throws {
        let source = LocalDoaDataSource()

        let catalogEN = try await source.getCatalog(language: .english)
        #expect(catalogEN.isEmpty == false)

        let dhikrEN = try await source.getDhikrBySlug(slug: "morning-dhikir", language: .english)
        #expect(dhikrEN.first?.title == "Morning Dhikr")

        let selectedID = try await source.getDoasBySlug(slug: "selected", language: .indonesian)
        let selectedEN = try await source.getDoasBySlug(slug: "selected", language: .english)
        #expect(selectedID.isEmpty == false)
        #expect(selectedID.first?.title != selectedEN.first?.title)
    }
}
