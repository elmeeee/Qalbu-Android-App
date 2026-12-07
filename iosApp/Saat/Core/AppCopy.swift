//
//  AppCopy.swift
//  Saat
//
//  Single entry point for user-facing copy. Looks up the shared strings first, then
//  the small set of strings that exist only on iOS, in all nine app languages.
//  Never branch on `== .english` in a view: that is what leaked Indonesian into
//  every other language.
//

import Foundation
import shared

@MainActor
enum AppCopy {
    /// Column order: id, ms, en, de, tr, fr, ja, ko, pt.
    private static let order: [AppLanguage] = [
        .indonesian, .malay, .english, .german, .turkish, .french, .japanese, .korean, .portuguese
    ]

    private static let extra: [String: [String]] = [
        "note_saved": ["Catatan disimpan", "Nota disimpan", "Note saved", "Notiz gespeichert", "Not kaydedildi", "Note enregistrée", "メモを保存しました", "메모 저장됨", "Nota salva"],
        "notes": ["Catatan", "Nota", "Notes", "Notizen", "Notlar", "Notes", "メモ", "메모", "Notas"],
        "personal_notes": ["Catatan Pribadi", "Nota Peribadi", "Personal Notes", "Persönliche Notizen", "Kişisel Notlar", "Notes personnelles", "個人メモ", "개인 메모", "Notas pessoais"],
        "save_note": ["Simpan Catatan", "Simpan Nota", "Save Note", "Notiz speichern", "Notu Kaydet", "Enregistrer la note", "メモを保存", "메모 저장", "Salvar nota"],
        "add_bookmark": ["Simpan Bookmark", "Tambah Penanda", "Add Bookmark", "Lesezeichen setzen", "Yer İmi Ekle", "Ajouter un signet", "ブックマークを追加", "북마크 추가", "Adicionar marcador"],
        "tap_to_reveal": ["Ketuk untuk melihat", "Ketik untuk melihat", "Tap to reveal", "Zum Anzeigen tippen", "Göstermek için dokunun", "Touchez pour révéler", "タップして表示", "탭하여 보기", "Toque para revelar"],
        "analyzing_verse": ["Menganalisis ayat…", "Menganalisis ayat…", "Analyzing verse…", "Vers wird analysiert…", "Ayet analiz ediliyor…", "Analyse du verset…", "節を分析中…", "절 분석 중…", "Analisando o versículo…"],
        "ai_spiritual_reflection": ["Renungan Spiritual AI", "Renungan Rohani AI", "AI Spiritual Reflection", "KI-Spirituelle Betrachtung", "Yapay Zeka Manevi Tefekkür", "Réflexion spirituelle IA", "AIによる霊的な考察", "AI 영적 묵상", "Reflexão espiritual com IA"],
        "generating_reflection": ["Membuat Renungan Spiritual AI", "Membuat Renungan Rohani AI", "Generating AI Spiritual Reflection", "KI-Betrachtung wird erstellt", "Yapay zeka tefekkürü oluşturuluyor", "Génération de la réflexion IA", "AIの考察を生成中", "AI 영적 묵상 생성 중", "Gerando reflexão espiritual com IA"],
        "write_reflection": ["Tulis catatan atau renungan pribadi Anda di bawah", "Tulis catatan atau renungan peribadi anda di bawah", "Write your personal reflection or note below", "Schreiben Sie unten Ihre persönliche Betrachtung oder Notiz", "Kişisel tefekkürünüzü veya notunuzu aşağıya yazın", "Écrivez votre réflexion ou note personnelle ci-dessous", "個人的な考察やメモを下に書いてください", "아래에 개인 묵상이나 메모를 작성하세요", "Escreva sua reflexão ou nota pessoal abaixo"],
        "shared_via_app": ["Dibagikan via Aplikasi Saat", "Dikongsi melalui aplikasi Saat", "Shared via Saat App", "Geteilt über die Saat-App", "Saat uygulamasıyla paylaşıldı", "Partagé via l'application Saat", "Saat アプリで共有", "Saat 앱으로 공유", "Compartilhado pelo app Saat"],
        "tap_anywhere_to_count": ["Ketuk di mana saja untuk menghitung", "Ketik di mana-mana untuk menghitung", "Tap anywhere to count", "Überall tippen zum Zählen", "Saymak için her yere dokunun", "Touchez n'importe où pour compter", "どこでもタップしてカウント", "아무 곳이나 탭하여 세기", "Toque em qualquer lugar para contar"],
        "letters": ["Huruf", "Huruf", "Letters", "Buchstaben", "Harfler", "Lettres", "文字", "글자", "Letras"],
        "how_to_read": ["Cara Membaca", "Cara Membaca", "How to Read", "So liest man", "Nasıl okunur", "Comment lire", "読み方", "읽는 법", "Como ler"],
        "examples": ["Contoh", "Contoh", "Examples", "Beispiele", "Örnekler", "Exemples", "例", "예시", "Exemplos"],
        "back_to_menu": ["Kembali ke Menu", "Kembali ke Menu", "Back to Menu", "Zurück zum Menü", "Menüye dön", "Retour au menu", "メニューに戻る", "메뉴로 돌아가기", "Voltar ao menu"],
        "reading_now": ["Sekarang", "Sekarang", "Now", "Jetzt", "Şimdi", "Maintenant", "今", "지금", "Agora"],
        "at_time": ["Pukul", "Pukul", "At", "Um", "Saat", "À", "時刻", "시각", "Às"],
        "round_label": ["Putaran", "Pusingan", "Round", "Runde", "Tur", "Tour", "ラウンド", "라운드", "Rodada"],
        "progress_of_target": ["%1$@ dari target", "%1$@ daripada sasaran", "%1$@ of target", "%1$@ des Ziels", "hedefin %1$@", "%1$@ de l'objectif", "目標の%1$@", "목표의 %1$@", "%1$@ da meta"],
        "lifetime_total": ["Total: %1$@", "Jumlah: %1$@", "Lifetime: %1$@", "Gesamt: %1$@", "Toplam: %1$@", "Total : %1$@", "合計: %1$@", "총계: %1$@", "Total: %1$@"],
        "next_label": ["Berikutnya", "Seterusnya", "Next", "Nächste", "Sonraki", "Suivant", "次", "다음", "Próximo"]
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
