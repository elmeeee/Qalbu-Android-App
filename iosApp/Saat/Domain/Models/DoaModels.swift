//
//  DoaModels.swift
//  Saat
//
//  Created by Elmee on 25/06/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//
//  Doa and dhikr JSON stores text either as a plain string or as a per-language map
//  (`{"id": ..., "ms": ..., "en": ...}`). Resolution follows Android's DoaLocaleOverlay:
//  active language, then English, then Indonesian, then Malay, then the plain value.
//

import Foundation

/// Plain string or per-language map.
internal struct LocalizedText: Codable, Hashable, Sendable {
    internal let defaultValue: String?
    internal let map: [String: String]

    internal init(defaultValue: String?, map: [String: String] = [:]) {
        self.defaultValue = defaultValue
        self.map = map
    }

    internal init(from decoder: Decoder) throws {
        let container = try decoder.singleValueContainer()
        if let text = try? container.decode(String.self) {
            self.init(defaultValue: text)
            return
        }
        if let dict = try? container.decode([String: String].self) {
            self.init(defaultValue: dict["en"] ?? dict["id"] ?? dict["ms"], map: dict)
            return
        }
        self.init(defaultValue: nil)
    }

    internal func encode(to encoder: Encoder) throws {
        var container = encoder.singleValueContainer()
        if map.isEmpty {
            try container.encode(defaultValue)
        } else {
            try container.encode(map)
        }
    }

    internal func resolve(_ language: AppLanguage) -> String? {
        guard map.isEmpty == false else { return defaultValue }
        return [language.rawValue, "en", "id", "ms"]
            .compactMap { map[$0] }
            .first { !$0.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty } ?? defaultValue
    }
}

internal struct DoaCategory: Codable, Hashable, Sendable {
    internal let id: String?
    internal let name: LocalizedText?
    internal let slug: String?
    internal let photo: String?
}

internal struct DoaItem: Codable, Hashable, Sendable, Identifiable {
    internal var id: String {
        return _id ?? UUID().uuidString
    }
    private let _id: String?
    internal private(set) var title: String?
    internal private(set) var arabic: String?
    internal private(set) var latin: String?
    internal private(set) var translation: String?
    internal private(set) var notes: String?
    internal private(set) var fawaid: String?
    internal private(set) var source: String?
    internal private(set) var category: String?
    internal private(set) var categories: DoaCategory?

    private let titleText: LocalizedText?
    private let translationText: LocalizedText?
    private let notesText: LocalizedText?
    private let fawaidText: LocalizedText?

    private enum CodingKeys: String, CodingKey {
        case _id = "id"
        case title, arabic, latin, translation, notes, fawaid, source, category, categories
    }

    internal init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        _id = try container.decodeIfPresent(String.self, forKey: ._id)
        titleText = try? container.decodeIfPresent(LocalizedText.self, forKey: .title)
        translationText = try? container.decodeIfPresent(LocalizedText.self, forKey: .translation)
        arabic = try container.decodeIfPresent(String.self, forKey: .arabic)
        latin = try container.decodeIfPresent(String.self, forKey: .latin)
        notesText = try container.decodeIfPresent(LocalizedText.self, forKey: .notes)
        fawaidText = try container.decodeIfPresent(LocalizedText.self, forKey: .fawaid)
        notes = notesText?.resolve(.english)
        fawaid = fawaidText?.resolve(.english)
        source = try container.decodeIfPresent(String.self, forKey: .source)
        category = try container.decodeIfPresent(String.self, forKey: .category)
        categories = try container.decodeIfPresent(DoaCategory.self, forKey: .categories)
        title = titleText?.resolve(.english)
        translation = translationText?.resolve(.english)
    }

    internal func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encodeIfPresent(_id, forKey: ._id)
        try container.encodeIfPresent(title, forKey: .title)
        try container.encodeIfPresent(arabic, forKey: .arabic)
        try container.encodeIfPresent(latin, forKey: .latin)
        try container.encodeIfPresent(translation, forKey: .translation)
        try container.encodeIfPresent(notesText, forKey: .notes)
        try container.encodeIfPresent(fawaidText, forKey: .fawaid)
        try container.encodeIfPresent(source, forKey: .source)
        try container.encodeIfPresent(category, forKey: .category)
        try container.encodeIfPresent(categories, forKey: .categories)
    }

    /// Copy with title and translation resolved for `language`.
    internal func localized(_ language: AppLanguage) -> DoaItem {
        var copy = self
        copy.title = titleText?.resolve(language) ?? title
        copy.translation = translationText?.resolve(language) ?? translation
        copy.notes = notesText?.resolve(language) ?? notes
        copy.fawaid = fawaidText?.resolve(language) ?? fawaid
        return copy
    }
}

internal struct DoaListResponse: Codable, Sendable {
    internal let success: Bool?
    internal let message: String?
    internal let data: [DoaItem]?
}

internal struct DhikrContentItem: Codable, Hashable, Sendable {
    internal let id: String?
    internal private(set) var title: String?
    internal let arabic: String?
    internal let latin: String?
    internal private(set) var translation: String?
    internal private(set) var notes: String?
    internal private(set) var fawaid: String?
    internal let source: String?
    internal let repeatCount: Int?

    private let titleText: LocalizedText?
    private let translationText: LocalizedText?
    private let notesText: LocalizedText?
    private let fawaidText: LocalizedText?

    private enum CodingKeys: String, CodingKey {
        case repeatCount = "repeat_count"
        case id, title, arabic, latin, translation, fawaid, notes, source
    }

    internal init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        id = try container.decodeIfPresent(String.self, forKey: .id)
        titleText = try? container.decodeIfPresent(LocalizedText.self, forKey: .title)
        translationText = try? container.decodeIfPresent(LocalizedText.self, forKey: .translation)
        notesText = try? container.decodeIfPresent(LocalizedText.self, forKey: .notes)
        arabic = try container.decodeIfPresent(String.self, forKey: .arabic)
        latin = try container.decodeIfPresent(String.self, forKey: .latin)
        fawaidText = try container.decodeIfPresent(LocalizedText.self, forKey: .fawaid)
        fawaid = fawaidText?.resolve(.english)
        source = try container.decodeIfPresent(String.self, forKey: .source)
        repeatCount = try container.decodeIfPresent(Int.self, forKey: .repeatCount)
        title = titleText?.resolve(.english)
        translation = translationText?.resolve(.english)
        notes = notesText?.resolve(.english)
    }

    internal func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encodeIfPresent(id, forKey: .id)
        try container.encodeIfPresent(title, forKey: .title)
        try container.encodeIfPresent(arabic, forKey: .arabic)
        try container.encodeIfPresent(latin, forKey: .latin)
        try container.encodeIfPresent(translation, forKey: .translation)
        try container.encodeIfPresent(fawaidText, forKey: .fawaid)
        try container.encodeIfPresent(notesText, forKey: .notes)
        try container.encodeIfPresent(source, forKey: .source)
        try container.encodeIfPresent(repeatCount, forKey: .repeatCount)
    }

    internal func localized(_ language: AppLanguage) -> DhikrContentItem {
        var copy = self
        copy.title = titleText?.resolve(language) ?? title
        copy.translation = translationText?.resolve(language) ?? translation
        copy.notes = notesText?.resolve(language) ?? notes
        copy.fawaid = fawaidText?.resolve(language) ?? fawaid
        return copy
    }
}

internal struct DhikrBundle: Codable, Hashable, Sendable, Identifiable {
    internal var id: String {
        return title ?? UUID().uuidString
    }
    internal private(set) var title: String?
    internal let category: String?
    internal let compiledBy: String?
    internal private(set) var content: [DhikrContentItem]?

    private enum CodingKeys: String, CodingKey {
        case compiledBy = "compiled_by"
        case title, category, content
    }

    /// Bundle title in the active language. Mirrors DoaLocaleOverlay.localizeDhikr:
    /// Malay and Indonesian have their own names, every other language uses English.
    internal func localized(_ language: AppLanguage) -> DhikrBundle {
        var copy = self
        copy.title = Self.bundleTitle(slug: category, language: language) ?? title
        copy.content = content?.map { $0.localized(language) }
        return copy
    }

    private static func bundleTitle(slug: String?, language: AppLanguage) -> String? {
        guard let slug else { return nil }
        let names: [String: (ms: String, id: String, en: String)] = [
            "morning-dhikir": ("Zikir Pagi", "Zikir Pagi", "Morning Dhikr"),
            "evening-dhikir": ("Zikir Petang", "Zikir Petang", "Evening Dhikr"),
            "dhikir-after-salah": ("Zikir Selepas Solat", "Zikir Setelah Salat", "Dhikr After Prayer"),
            "sleep-dhikir": ("Zikir Sebelum Tidur", "Zikir Sebelum Tidur", "Dhikr Before Sleep"),
            "dzikiralmathuratkubro": ("Al-Mathurat Kubra", "Al-Mathurat Kubra", "Al-Mathurat Kubra"),
            "dzikiralmathuratsughro": ("Al-Mathurat Sughra", "Al-Mathurat Sughra", "Al-Mathurat Sughra")
        ]
        guard let name = names[slug] else { return nil }
        switch language {
        case .malay: return name.ms
        case .indonesian: return name.id
        default: return name.en
        }
    }
}

internal struct DhikrListResponse: Codable, Sendable {
    internal let success: Bool?
    internal let message: String?
    internal let data: [DhikrBundle]?
}

internal struct DoaCategoriesResponse: Codable, Sendable {
    internal let success: Bool?
    internal let message: String?
    internal let data: [DoaCategory]?
}

internal enum DoaCatalogKind: String, Codable, Sendable {
    case doa = "DOA"
    case dhikr = "DHIKR"
}

internal struct DoaCatalogEntry: Codable, Hashable, Sendable, Identifiable {
    internal var id: String { slug }
    internal let slug: String
    internal let title: String
    internal let kind: DoaCatalogKind
}
