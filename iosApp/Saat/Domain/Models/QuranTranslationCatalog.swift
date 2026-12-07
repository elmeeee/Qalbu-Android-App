//
//  QuranTranslationCatalog.swift
//  Saat
//
//  The translations shipped in the local Quran database. Ids match
//  LocalQuranDataSource.translationSpec, so a saved id always resolves to a column.
//

import Foundation

enum QuranTranslationCatalog {
    struct Entry: Sendable {
        let id: Int
        let language: String
        let authorName: String
        let name: String
    }

    static let entries: [Entry] = [
        Entry(id: 33, language: "indonesian", authorName: "Kementerian Agama RI", name: "Kemenag"),
        Entry(id: 2, language: "english", authorName: "Sahih International", name: "Sahih International"),
        Entry(id: 3, language: "malay", authorName: "DBP", name: "Malay"),
        Entry(id: 5, language: "german", authorName: "Bubenheim & Elyas", name: "German"),
        Entry(id: 6, language: "turkish", authorName: "Diyanet İşleri", name: "Turkish"),
        Entry(id: 7, language: "french", authorName: "Muhammad Hamidullah", name: "French"),
        Entry(id: 8, language: "japanese", authorName: "Japanese", name: "Japanese"),
        Entry(id: 9, language: "korean", authorName: "Korean", name: "Korean"),
        Entry(id: 10, language: "portuguese", authorName: "Samir El-Hayek", name: "Portuguese")
    ]

    static func isKnown(_ id: Int) -> Bool {
        entries.contains { $0.id == id } || [1, 4, 20, 22, 39, 84, 131].contains(id)
    }

    /// Language code the app uses for a translation id, for ordering and matching.
    static func languageCode(for id: Int) -> String {
        switch id {
        case 2, 20, 84, 131: return "english"
        case 3, 39: return "malay"
        case 4, 22, 33, 1: return "indonesian"
        default: return entries.first { $0.id == id }?.language ?? "indonesian"
        }
    }

    /// Translations with the active app language first, then the rest.
    static func all(activeLanguage: String) -> [QuranTranslation] {
        let preferred = languageFamily(for: activeLanguage)
        return entries
            .sorted { a, b in
                let aPref = a.language == preferred
                let bPref = b.language == preferred
                if aPref != bPref { return aPref }
                if a.language != b.language { return a.language < b.language }
                return a.authorName < b.authorName
            }
            .map { entry in
                QuranTranslation(
                    id: entry.id,
                    name: entry.name,
                    authorName: entry.authorName,
                    slug: nil,
                    languageName: entry.language,
                    translatedName: QuranTranslation.TranslatedName(name: entry.name, languageName: entry.language)
                )
            }
    }

    /// Maps an app language code (id, ms, en, ...) to the language name used in the list.
    static func languageFamily(for appLanguage: String) -> String {
        switch appLanguage.lowercased().prefix(2) {
        case "id", "in": return "indonesian"
        case "ms": return "malay"
        case "de": return "german"
        case "tr": return "turkish"
        case "fr": return "french"
        case "ja": return "japanese"
        case "ko": return "korean"
        case "pt": return "portuguese"
        default: return "english"
        }
    }

    /// Translation the reader uses for an app language (matches Android translationForAppLanguage).
    static func translationId(for language: AppLanguage) -> Int {
        switch language {
        case .indonesian: return 33
        case .malay: return 3
        case .english: return 2
        case .german: return 5
        case .turkish: return 6
        case .french: return 7
        case .japanese: return 8
        case .korean: return 9
        case .portuguese: return 10
        }
    }

    /// App language a translation id belongs to. Ids 1 and 4 are the older Indonesian ids.
    static func appLanguage(forTranslationId id: Int) -> AppLanguage? {
        switch id {
        case 1, 4, 22, 33, 39: return .indonesian
        case 2, 20, 84, 131: return .english
        case 3: return .malay
        case 5: return .german
        case 6: return .turkish
        case 7: return .french
        case 8: return .japanese
        case 9: return .korean
        case 10: return .portuguese
        default: return nil
        }
    }

    /// Name shown in the translator sheet and stored for the profile subtitle.
    static func displayName(for id: Int) -> String {
        entries.first { $0.id == id }?.authorName ?? "Kementerian Agama RI"
    }

    /// Native display language for a list language name.
    static func appLanguage(for languageName: String) -> AppLanguage {
        switch languageName.lowercased() {
        case "indonesian": return .indonesian
        case "malay": return .malay
        case "german": return .german
        case "turkish": return .turkish
        case "french": return .french
        case "japanese": return .japanese
        case "korean": return .korean
        case "portuguese": return .portuguese
        default: return .english
        }
    }
}
