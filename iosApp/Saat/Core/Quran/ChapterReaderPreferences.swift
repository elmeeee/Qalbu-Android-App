//
//  ChapterReaderPreferences.swift
//  Sāat
//
//  Created by Elmee on 25/04/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import Foundation

enum ChapterReaderPreferences {
    static let translationIdKey = "chapterReaderTranslationId"
    static let translationNameKey = "chapterReaderTranslationName"

    static let translationDidChangeNotification = Notification.Name("chapterReaderTranslationDidChange")

    static var defaultTranslationId: Int {
        33 // Indonesian Kemenag translation ID default
    }

    static func selectedTranslationId(defaults: UserDefaults = .standard) -> Int {
        let saved = defaults.integer(forKey: translationIdKey)
        return saved > 0 ? saved : defaultTranslationId
    }

    static func selectedTranslationIdQueryValue(defaults: UserDefaults = .standard) -> String {
        String(selectedTranslationId(defaults: defaults))
    }

    /// Keeps the reading translation in the app language, the same rule as Android's
    /// TranslationPreferencesStore: a saved translation stays only when its language
    /// matches the app language. Otherwise the app language's translation is used.
    static func reconcileTranslation(for language: AppLanguage, defaults: UserDefaults = .standard) {
        let saved = defaults.integer(forKey: translationIdKey)
        if saved > 0, QuranTranslationCatalog.isKnown(saved) {
            let savedLanguage = QuranTranslationCatalog.appLanguage(forTranslationId: saved)
            if savedLanguage == language { return }
        }
        let target = QuranTranslationCatalog.translationId(for: language)
        guard saved != target else { return }
        defaults.set(target, forKey: translationIdKey)
        defaults.set(QuranTranslationCatalog.displayName(for: target), forKey: translationNameKey)
        notifyTranslationDidChange()
    }

    static func notifyTranslationDidChange() {
        NotificationCenter.default.post(name: translationDidChangeNotification, object: nil)
    }
}

/// The two reading styles offered on Android: one ayah per page, or a continuous scroll.
enum ChapterReadingStyle: String, CaseIterable, Identifiable {
    case pager
    case scroll

    static let storageKey = "chapterReaderStyle"

    var id: String { rawValue }
}
