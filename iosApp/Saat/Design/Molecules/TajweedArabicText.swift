//
//  TajweedArabicText.swift
//  Saat
//
//  Native tajweed rendering for one ayah. Replaces the WebView path, which
//  corrupted colored spans and loaded asynchronously (the "not smooth" feel).
//  Colors and ayah-end ornament follow the Android TajweedAnnotatedText.
//

import SwiftUI
internal import UIKit

@MainActor
enum TajweedArabicText {
    /// A run of text and the tajweed class it belongs to (nil = plain).
    private struct Segment {
        let text: String
        let className: String?
    }

    static let linkScheme = "saat-tajweed"

    /// Attributed Arabic for one verse. Tajweed-colored runs carry a link so a tap can open the rule.
    static func make(
        verse: RandomAyahPayload,
        showTajweed: Bool,
        fontSize: CGFloat,
        baseColor: UIColor = UIColor(Color.Token.slate900)
    ) -> AttributedString {
        let font = SaatTypography.quranArabicUIFont(size: fontSize)
        var segments: [Segment]

        if showTajweed, let html = verse.textUthmaniTajweed?.trimmingCharacters(in: .whitespacesAndNewlines), html.isEmpty == false {
            segments = segmentsFromTajweedHTML(html)
        } else if showTajweed, let plain = verse.textUthmani?.trimmingCharacters(in: .whitespacesAndNewlines), plain.isEmpty == false {
            segments = segmentsFromLocalEngine(removingAyahEnd(plain))
        } else {
            let plain = (verse.textUthmaniTajweed ?? verse.textUthmani ?? verse.displayText ?? "").strippingHTMLToPlainText()
            segments = [Segment(text: removingAyahEnd(plain), className: nil)]
        }

        let result = NSMutableAttributedString()
        for segment in segments where segment.text.isEmpty == false {
            result.append(attributedRun(segment, font: font, baseColor: baseColor))
        }

        if let number = verse.resolvedVerseNumber, number > 0 {
            let marker = NSAttributedString(
                string: " \u{06DD}\(easternArabicDigits(number))",
                attributes: [
                    .font: SaatTypography.quranArabicUIFont(size: fontSize * 0.85),
                    .foregroundColor: UIColor(Color(hex: 0xFFB45309))
                ]
            )
            result.append(marker)
        }

        let paragraph = NSMutableParagraphStyle()
        paragraph.alignment = .center
        paragraph.baseWritingDirection = .rightToLeft
        paragraph.lineSpacing = fontSize * 0.45
        result.addAttribute(.paragraphStyle, value: paragraph, range: NSRange(location: 0, length: result.length))

        return AttributedString(result)
    }

    /// Resolves a tap on a tajweed link to its rule.
    static func tajweedType(from url: URL) -> TajweedType? {
        guard url.scheme == linkScheme else { return nil }
        return TajweedType(rawValue: url.lastPathComponent)
    }

    // MARK: - Runs

    private static func attributedRun(_ segment: Segment, font: UIFont, baseColor: UIColor) -> NSAttributedString {
        var attributes: [NSAttributedString.Key: Any] = [
            .font: font,
            .foregroundColor: color(for: segment.className, base: baseColor)
        ]
        if let className = segment.className, let type = TajweedType(rawValue: className) {
            attributes[.link] = URL(string: "\(linkScheme)://tajweed/\(type.rawValue)")
        }
        return NSAttributedString(string: segment.text, attributes: attributes)
    }

    private static func color(for className: String?, base: UIColor) -> UIColor {
        guard let className else { return base }
        switch className {
        case "ham_wasl", "silent", "laam_shamsiya", "laam_shamsiyah": return UIColor(hex: 0xFFAAAAAA)
        case "madda_normal": return UIColor(hex: 0xFF537FFF)
        case "madda_permissible": return UIColor(hex: 0xFF4050FF)
        case "madda_necessary": return UIColor(hex: 0xFF000EBC)
        case "madda_obligatory": return UIColor(hex: 0xFF2144C1)
        case "qalaqah", "qalqalah": return UIColor(hex: 0xFFDD0008)
        case "ikhafa_shafawi": return UIColor(hex: 0xFFD500B7)
        case "ikhafa": return UIColor(hex: 0xFF9400A8)
        case "iqlab": return UIColor(hex: 0xFF26BFFD)
        case "idgham_shafawi", "idgham_mimi", "idgham_ghunnah", "idgham_wo_ghunnah": return UIColor(hex: 0xFF169200)
        case "idgham_mutajanisayn", "idgham_mutaqaribayn": return UIColor(hex: 0xFFA1A1A1)
        case "ghunnah": return UIColor(hex: 0xFFFF7E1E)
        case "end": return UIColor(hex: 0xFFD6A100)
        default: return base
        }
    }

    // MARK: - Tajweed HTML (from the content API)

    /// Walks the tag stream instead of rewriting the string. Nested or overlapping
    /// spans can't corrupt the text this way. Ayah-end ornaments are dropped.
    private static func segmentsFromTajweedHTML(_ html: String) -> [Segment] {
        let ns = html as NSString
        let tagRegex = try! NSRegularExpression(pattern: "<[^>]+>")
        let classRegex = try! NSRegularExpression(pattern: "class\\s*=\\s*['\"]?([A-Za-z_\\-]+)")

        var segments: [Segment] = []
        var stack: [(className: String?, skip: Bool)] = []
        var cursor = 0

        func emitText(_ raw: String) {
            guard raw.isEmpty == false, stack.contains(where: { $0.skip }) == false else { return }
            let text = decodeEntities(raw)
            guard text.isEmpty == false else { return }
            let className = stack.last(where: { $0.className != nil })?.className
            segments.append(Segment(text: text, className: className))
        }

        for match in tagRegex.matches(in: html, range: NSRange(location: 0, length: ns.length)) {
            emitText(ns.substring(with: NSRange(location: cursor, length: match.range.location - cursor)))
            cursor = match.range.location + match.range.length

            let tag = ns.substring(with: match.range).lowercased()
            if tag.hasPrefix("<br") {
                emitText(" ")
            } else if tag.hasPrefix("</") {
                if stack.isEmpty == false { stack.removeLast() }
            } else if tag.hasSuffix("/>") == false {
                var className: String?
                if let classMatch = classRegex.firstMatch(in: tag, range: NSRange(location: 0, length: (tag as NSString).length)) {
                    className = (tag as NSString).substring(with: classMatch.range(at: 1))
                }
                let skip = className?.contains("ayah-end") == true
                stack.append((className: className, skip: skip))
            }
        }
        emitText(ns.substring(from: cursor))
        return segments
    }

    // MARK: - Local engine (uncolored text from the API)

    /// Runs the on-device tajweed engine. Overlapping matches are resolved by keeping
    /// the earliest, longest one, so ranges never splice into each other.
    private static func segmentsFromLocalEngine(_ text: String) -> [Segment] {
        let scalars = Array(text.unicodeScalars)
        let results = TajweedEngine.applyTajweed(text).sorted {
            $0.start == $1.start ? $0.end > $1.end : $0.start < $1.start
        }

        var segments: [Segment] = []
        var cursor = 0
        for result in results where result.start >= cursor && result.end <= scalars.count && result.start < result.end {
            if result.start > cursor {
                segments.append(Segment(text: string(scalars[cursor..<result.start]), className: nil))
            }
            segments.append(Segment(text: string(scalars[result.start..<result.end]), className: result.type.rawValue))
            cursor = result.end
        }
        if cursor < scalars.count {
            segments.append(Segment(text: string(scalars[cursor..<scalars.count]), className: nil))
        }
        return segments
    }

    private static func string(_ slice: ArraySlice<Unicode.Scalar>) -> String {
        String(String.UnicodeScalarView(slice))
    }

    // MARK: - Helpers

    private static func removingAyahEnd(_ text: String) -> String {
        var result = text.replacingOccurrences(of: "\u{06DD}", with: "")
        result = result.replacingOccurrences(
            of: "[\\s\u{200C}-\u{200F}]*[\u{0660}-\u{0669}\u{06F0}-\u{06F9}]+$",
            with: "",
            options: .regularExpression
        )
        return result.trimmingCharacters(in: .whitespacesAndNewlines)
    }

    private static func decodeEntities(_ text: String) -> String {
        text
            .replacingOccurrences(of: "&nbsp;", with: " ")
            .replacingOccurrences(of: "&quot;", with: "\"")
            .replacingOccurrences(of: "&#39;", with: "'")
            .replacingOccurrences(of: "&amp;", with: "&")
    }

    private static func easternArabicDigits(_ value: Int) -> String {
        let table = ["\u{0660}", "\u{0661}", "\u{0662}", "\u{0663}", "\u{0664}", "\u{0665}", "\u{0666}", "\u{0667}", "\u{0668}", "\u{0669}"]
        return String(value).compactMap { $0.wholeNumberValue }.map { table[$0] }.joined()
    }
}

private extension UIColor {
    convenience init(hex: UInt) {
        self.init(
            red: CGFloat((hex >> 16) & 0xFF) / 255,
            green: CGFloat((hex >> 8) & 0xFF) / 255,
            blue: CGFloat(hex & 0xFF) / 255,
            alpha: 1
        )
    }
}
