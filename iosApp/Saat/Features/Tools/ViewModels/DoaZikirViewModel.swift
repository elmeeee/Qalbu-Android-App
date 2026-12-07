//
//  DoaZikirViewModel.swift
//  Saat
//
//  Created by Elmee on 25/06/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import Foundation
import Observation

@MainActor
@Observable
final class DoaZikirViewModel {
    var isLoading = false
    var catalog: [DoaCatalogEntry] = []
    var selectedSlug: String? = nil
    var selectedTitle: String? = nil
    var doaItems: [DoaItem] = []
    var dhikrBundles: [DhikrBundle] = []
    var errorMessage: String? = nil

    private let dataSource = LocalDoaDataSource()

    init() {}

    private var language: AppLanguage { AppLanguageManager.shared.currentLanguage }

    func loadCatalog() async {
        if isLoading { return }
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            catalog = try await dataSource.getCatalog(language: language)
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    func selectCategory(_ entry: DoaCatalogEntry) async {
        isLoading = true
        selectedSlug = entry.slug
        selectedTitle = entry.title
        doaItems = []
        dhikrBundles = []
        errorMessage = nil
        defer { isLoading = false }

        do {
            if entry.kind == .dhikr {
                dhikrBundles = try await dataSource.getDhikrBySlug(slug: entry.slug, language: language)
            } else {
                doaItems = try await dataSource.getDoasBySlug(slug: entry.slug, language: language)
            }
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    /// Reloads titles and content after the app language changes, keeping the open category.
    func reloadForLanguageChange() async {
        await loadCatalog()
        guard let slug = selectedSlug, let entry = catalog.first(where: { $0.slug == slug }) else { return }
        await selectCategory(entry)
    }

    func clearSelection() {
        selectedSlug = nil
        selectedTitle = nil
        doaItems = []
        dhikrBundles = []
    }
}
