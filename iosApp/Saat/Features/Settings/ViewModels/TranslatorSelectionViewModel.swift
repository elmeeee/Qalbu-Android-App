//
//  TranslatorSelectionViewModel.swift
//  Saat
//
//  Created by Elmee on 25/04/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import Foundation
import Observation

@MainActor
@Observable
final class TranslatorSelectionViewModel {
    var searchQuery = ""
    var translations: [QuranTranslation] = []
    var isLoading = false
    var errorMessage: String?

    private let contentRepository: QuranContentRepository

    init(contentRepository: QuranContentRepository) {
        self.contentRepository = contentRepository
    }

    var filteredTranslations: [QuranTranslation] {
        let query = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines)
        guard query.isEmpty == false else { return translations }
        return translations.filter { trans in
            trans.authorName.localizedCaseInsensitiveContains(query)
                || trans.name.localizedCaseInsensitiveContains(query)
                || trans.languageName.localizedCaseInsensitiveContains(query)
        }
    }

    func loadTranslations(language: String = AppLanguageManager.shared.currentLanguage.rawValue) async {
        isLoading = true
        errorMessage = nil
        do {
            // Ordering depends on the app language, so reload whenever it changes.
            let res = try await contentRepository.getTranslations(language: language)
            translations = res.translations
        } catch {
            errorMessage = error.localizedDescription
        }
        isLoading = false
    }

    func displayName(for translation: QuranTranslation) -> String {
        translation.authorName.isEmpty ? translation.name : translation.authorName
    }

    func subtitle(for translation: QuranTranslation) -> String {
        let language = QuranTranslationCatalog.appLanguage(for: translation.languageName)
        return "\(language.displayName) · \(translation.name)"
    }
}
