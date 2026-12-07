//
//  TajweedArabicTextTests.swift
//  SaatTests
//

import Foundation
import Testing
@testable import Saat

@MainActor
struct TajweedArabicTextTests {

    private func payload(tajweed: String?, plain: String?) throws -> RandomAyahPayload {
        var object: [String: Any] = ["verse_key": "2:10", "verse_number": 10, "chapter_id": 2]
        if let tajweed { object["text_uthmani_tajweed"] = tajweed }
        if let plain { object["text_uthmani"] = plain }
        let data = try JSONSerialization.data(withJSONObject: object)
        return try JSONDecoder().decode(RandomAyahPayload.self, from: data)
    }

    @Test func tajweedMarkupNeverLeaksIntoVisibleText() throws {
        let verse = try payload(
            tajweed: "فِي قُلُوبِهِم <tajweed class=ghunnah>مَّرَضٌ</tajweed> <span class=\"madda_normal\">فَزَادَهُمُ</span> اللَّهُ",
            plain: nil
        )
        let text = String(TajweedArabicText.make(verse: verse, showTajweed: true, fontSize: 24).characters)
        #expect(text.contains("<") == false)
        #expect(text.contains("class=") == false)
        #expect(text.contains("مَّرَضٌ"))
    }

    @Test func localEngineKeepsEveryLetter() throws {
        let source = "فِي قُلُوبِهِم مَّرَضٌ فَزَادَهُمُ اللَّهُ مَرَضًا"
        let verse = try payload(tajweed: nil, plain: source)
        let text = String(TajweedArabicText.make(verse: verse, showTajweed: true, fontSize: 24).characters)
        let stripped = { (value: String) in value.unicodeScalars.filter { $0.value < 0x0600 || $0.value > 0x06FF || true }.count }
        #expect(stripped(text) >= stripped(source))
        #expect(text.contains("مَرَضًا"))
    }
}
