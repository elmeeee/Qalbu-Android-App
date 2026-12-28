//
//  AppCopy.swift
//  Saat
//
//  Single entry point for user-facing copy. Looks up the shared strings first, then
//  the small set of strings that exist only on iOS, in the three supported app languages.
//  Never branch on `== .english` in a view: that is what leaked Indonesian into
//  every other language.
//

import Foundation
import shared

@MainActor
enum AppCopy {
    /// Column order: id, ms, en.
    private static let order: [AppLanguage] = [
        .indonesian, .malay, .english
    ]

    private static let extra: [String: [String]] = [
        "note_saved": ["Catatan disimpan", "Nota disimpan", "Note saved"],
        "notes": ["Catatan", "Nota", "Notes"],
        "personal_notes": ["Catatan Pribadi", "Nota Peribadi", "Personal Notes"],
        "save_note": ["Simpan Catatan", "Simpan Nota", "Save Note"],
        "add_bookmark": ["Simpan Bookmark", "Tambah Penanda", "Add Bookmark"],
        "tap_to_reveal": ["Ketuk untuk melihat", "Ketik untuk melihat", "Tap to reveal"],
        "analyzing_verse": ["Menganalisis ayat…", "Menganalisis ayat…", "Analyzing verse…"],
        "ai_spiritual_reflection": ["Renungan Spiritual AI", "Renungan Rohani AI", "AI Spiritual Reflection"],
        "generating_reflection": ["Membuat Renungan Spiritual AI", "Membuat Renungan Rohani AI", "Generating AI Spiritual Reflection"],
        "write_reflection": ["Tulis catatan atau renungan pribadi Anda di bawah", "Tulis catatan atau renungan peribadi anda di bawah", "Write your personal reflection or note below"],
        "shared_via_app": ["Dibagikan via Aplikasi Saat", "Dikongsi melalui aplikasi Saat", "Shared via Saat App"],
        "tap_anywhere_to_count": ["Ketuk di mana saja untuk menghitung", "Ketik di mana-mana untuk menghitung", "Tap anywhere to count"],
        "letters": ["Huruf", "Huruf", "Letters"],
        "how_to_read": ["Cara Membaca", "Cara Membaca", "How to Read"],
        "examples": ["Contoh", "Contoh", "Examples"],
        "back_to_menu": ["Kembali ke Menu", "Kembali ke Menu", "Back to Menu"],
        "reading_now": ["Sekarang", "Sekarang", "Now"],
        "at_time": ["Pukul", "Pukul", "At"],
        "round_label": ["Putaran", "Pusingan", "Round"],
        "progress_of_target": ["%1$@ dari target", "%1$@ daripada sasaran", "%1$@ of target"],
        "lifetime_total": ["Total: %1$@", "Jumlah: %1$@", "Lifetime: %1$@"],
        "next_label": ["Berikutnya", "Seterusnya", "Next"]
    ]

    /// Localized copy for `key` in the current app language.
    static func t(_ key: String) -> String {
        text(key, language: AppLanguageManager.shared.currentLanguage)
    }

    static func text(_ key: String, language: AppLanguage) -> String {
        if let row = extra[key], let index = order.firstIndex(of: language), row.indices.contains(index) {
            return row[index]
        }
        return SharedStrings.shared.get(key: key, langCode: language.rawValue)
    }

    /// Format with positional arguments, e.g. `format("live_countdown_towards_format", name)`.
    static func format(_ key: String, _ args: CVarArg...) -> String {
        let template = t(key)
        var result = template
        for (index, arg) in args.enumerated() {
            let value = String(describing: arg)
            result = result
                .replacingOccurrences(of: "%\(index + 1)$s", with: value)
                .replacingOccurrences(of: "%\(index + 1)$d", with: value)
                .replacingOccurrences(of: "%\(index + 1)$@", with: value)
        }
        return result
    }
}
