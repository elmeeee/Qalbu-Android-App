//
//  AppLanguageManager.swift
//  Sāat
//
//  Created by Sufiandy Elmy on 09/10/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import Foundation
import Combine
import shared

enum AppLanguage: String, CaseIterable, Identifiable {
    case english = "en"
    case indonesian = "id"
    case malay = "ms"
    case german = "de"
    case turkish = "tr"
    case french = "fr"
    case japanese = "ja"
    case korean = "ko"
    case portuguese = "pt"
    
    var id: String { rawValue }
    var localeIdentifier: String { rawValue }
    
    var displayName: String {
        switch self {
        case .english: return "English"
        case .indonesian: return "Bahasa Indonesia"
        case .malay: return "Bahasa Melayu"
        case .german: return "Deutsch"
        case .turkish: return "Türkçe"
        case .french: return "Français"
        case .japanese: return "日本語"
        case .korean: return "한국어"
        case .portuguese: return "Português"
        }
    }
    
    var shortLabel: String {
        switch self {
        case .english: return "English"
        case .indonesian: return "Indonesia"
        case .malay: return "Melayu"
        case .german: return "Deutsch"
        case .turkish: return "Türkçe"
        case .french: return "Français"
        case .japanese: return "日本語"
        case .korean: return "한국어"
        case .portuguese: return "Português"
        }
    }
    
    var flagImageName: String {
        switch self {
        case .english: return "ic_flag_en"
        case .indonesian: return "ic_flag_id"
        case .malay: return "ic_flag_ms"
        case .german: return "ic_flag_de"
        case .turkish: return "ic_flag_tr"
        case .french: return "ic_flag_fr"
        case .japanese: return "ic_flag_ja"
        case .korean: return "ic_flag_ko"
        case .portuguese: return "ic_flag_pt"
        }
    }
}

extension Notification.Name {
    static let appLanguageDidChange = Notification.Name("appLanguageDidChange")
}

@MainActor
class AppLanguageManager: ObservableObject {
    static let shared = AppLanguageManager()
    static let storageKey = "selected_app_language"
    
    @Published var currentLanguage: AppLanguage = .indonesian {
        didSet {
            UserDefaults.standard.set(currentLanguage.rawValue, forKey: Self.storageKey)
            ChapterReaderPreferences.reconcileTranslation(for: currentLanguage)
            NotificationCenter.default.post(name: .appLanguageDidChange, object: nil)
        }
    }
    
    private init() {
        if let raw = UserDefaults.standard.string(forKey: Self.storageKey),
           let lang = AppLanguage(rawValue: raw) {
            currentLanguage = lang
        } else {
            let localeLang = Locale.preferredLanguages.first ?? "id"
            if localeLang.hasPrefix("ms") {
                currentLanguage = .malay
            } else if localeLang.hasPrefix("id") || localeLang.hasPrefix("in") {
                currentLanguage = .indonesian
            } else if localeLang.hasPrefix("de") {
                currentLanguage = .german
            } else if localeLang.hasPrefix("tr") {
                currentLanguage = .turkish
            } else if localeLang.hasPrefix("fr") {
                currentLanguage = .french
            } else if localeLang.hasPrefix("ja") {
                currentLanguage = .japanese
            } else if localeLang.hasPrefix("ko") {
                currentLanguage = .korean
            } else if localeLang.hasPrefix("pt") {
                currentLanguage = .portuguese
            } else {
                currentLanguage = .english
            }
        }
        ChapterReaderPreferences.reconcileTranslation(for: currentLanguage)
    }
    
    func localize(_ key: String) -> String {
        return SharedStrings.shared.get(key: key, langCode: currentLanguage.rawValue)
    }
    
    func localizeFormatted(_ key: String, _ args: Any...) -> String {
        let format = localize(key)
        return formatString(format, with: args)
    }
    
    func formatString(_ format: String, with args: [Any]) -> String {
        guard !args.isEmpty else { return format }
        var result = format
        
        // 1. Replace positional specifiers: %1$s, %1$d, %1$f, %1$@, %1$ld, etc.
        for (index, arg) in args.enumerated() {
            let position = index + 1
            let argString = String(describing: arg)
            let specifiers = [
                "%\\(position)$s", "%\\(position)$d", "%\\(position)$f", 
                "%\\(position)$@", "%\\(position)$ld", "%\\(position)$lf"
            ]
            for spec in specifiers {
                result = result.replacingOccurrences(of: spec, with: argString)
            }
        }
        
        // 2. Sequential specifiers (%s, %d, %@, %f, etc.) replaced in order
        let regexPattern = #"%(?:[0-9]+\$)?(@|s|d|f|ld|lf)"#
        if let regex = try? NSRegularExpression(pattern: regexPattern, options: []) {
            var argIndex = 0
            while argIndex < args.count {
                let range = NSRange(result.startIndex..<result.endIndex, in: result)
                guard let match = regex.firstMatch(in: result, options: [], range: range),
                      let matchRange = Range(match.range, in: result) else {
                    break
                }
                let argString = String(describing: args[argIndex])
                result.replaceSubrange(matchRange, with: argString)
                argIndex += 1
            }
        }
        
        return result
    }
}
