//
//  TajweedArabicTextTests.swift
//  SaatTests
//

import Foundation
import Testing
@testable import Saat

@MainActor
struct TajweedArabicTextTests {

    private func payload(tajweed: String?, plain: String?) -> RandomAyahPayload {
        RandomAyahPayload(
            id: nil,
            verseNumber: 10,
            verseKey: "2:10",
            textIndopak: nil,
            textImlaeiSimple: nil,
            textImlaei: nil,
            textUthmani: plain,
            textUthmaniSimple: nil,
            textUthmaniTajweed: tajweed,
            textQpcHafs: nil,
            textQpcNastaleeqHafs: nil,
            textQpcNastaleeq: nil,
            textIndopakNastaleeq: nil,
            pageNumber: 1,
            juzNumber: 1,
            audio: nil,
            translations: nil,
            transliteration: nil
        )
    }

    @Test func tajweedMarkupNeverLeaksIntoVisibleText() {
        let verse = payload(
            tajweed: "فِي قُلُوبِهِم <tajweed class=ghunnah>مَّرَضٌ</tajweed> <span class=\"madda_normal\">فَزَادَهُمُ</span> اللَّهُ",
            plain: nil
        )
        let text = String(TajweedArabicText.make(verse: verse, showTajweed: true, fontSize: 24).characters)
        #expect(text.contains("<") == false)
        #expect(text.contains("class=") == false)
        #expect(text.contains("مَّرَضٌ"))
    }

    @Test func localEngineKeepsEveryLetter() {
        let source = "فِي قُلُوبِهِم مَّرَضٌ فَزَادَهُمُ اللَّهُ مَرَضًا"
        let verse = payload(tajweed: nil, plain: source)
        let text = String(TajweedArabicText.make(verse: verse, showTajweed: true, fontSize: 24).characters)
        let letters = { (value: String) in value.unicodeScalars.filter { $0.properties.generalCategory == .otherLetter }.count }
        #expect(letters(text) == letters(source))
        #expect(text.contains("مَرَضًا"))
    }
}
