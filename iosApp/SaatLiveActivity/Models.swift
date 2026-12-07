//
//  Models.swift
//  SaatLiveActivity
//
//  Created by Sufiandy Elmy on 09/10/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import ActivityKit
import Foundation
import SwiftUI

/// ActivityAttributes describing Live Prayer Countdown on Lock Screen & Dynamic Island.
/// Shared between the main app and widget extension (keep both copies in sync).
public struct PrayerCountdownAttributes: ActivityAttributes {
    /// Static context that does not change during the activity's lifetime.
    public let calculationMethod: String

    public init(calculationMethod: String = "Saat") {
        self.calculationMethod = calculationMethod
    }

    /// Dynamic state. `schedule` carries the upcoming prayer times so the widget can
    /// move to the next prayer on its own, without the app running.
    public struct ContentState: Codable, Hashable, Sendable {
        public let nextPrayerName: String
        public let nextPrayerTimeFormatted: String
        public let targetDate: Date
        public let currentPrayerName: String
        public let isApproaching: Bool
        public let locationName: String?
        public let schedule: [PrayerScheduleSlot]
        public let isEnglish: Bool

        public init(
            nextPrayerName: String,
            nextPrayerTimeFormatted: String,
            targetDate: Date,
            currentPrayerName: String,
            isApproaching: Bool = false,
            locationName: String? = nil,
            schedule: [PrayerScheduleSlot] = [],
            isEnglish: Bool = false
        ) {
            self.nextPrayerName = nextPrayerName
            self.nextPrayerTimeFormatted = nextPrayerTimeFormatted
            self.targetDate = targetDate
            self.currentPrayerName = currentPrayerName
            self.isApproaching = isApproaching
            self.locationName = locationName
            self.schedule = schedule
            self.isEnglish = isEnglish
        }
    }
}

/// One prayer time in the Live Activity schedule.
public struct PrayerScheduleSlot: Codable, Hashable, Sendable {
    /// Aladhan key: Fajr, Dhuhr, Asr, Maghrib, Isha.
    public let key: String
    /// Localized display name.
    public let name: String
    public let time: Date
    public let timeFormatted: String

    public init(key: String, name: String, time: Date, timeFormatted: String) {
        self.key = key
        self.name = name
        self.time = time
        self.timeFormatted = timeFormatted
    }
}

public struct QuranPlaybackAttributes: ActivityAttributes {
    public let surahName: String
    public let reciterName: String

    public init(surahName: String, reciterName: String) {
        self.surahName = surahName
        self.reciterName = reciterName
    }

    public struct ContentState: Codable, Hashable {
        public let verseLabel: String
        public let isPlaying: Bool
        public let progress: Double
        public let currentVerse: Int
        public let totalVerses: Int

        public init(
            verseLabel: String,
            isPlaying: Bool,
            progress: Double,
            currentVerse: Int,
            totalVerses: Int
        ) {
            self.verseLabel = verseLabel
            self.isPlaying = isPlaying
            self.progress = progress
            self.currentVerse = currentVerse
            self.totalVerses = totalVerses
        }
    }
}

extension Color {
    init(hex: UInt, alpha: Double = 1.0) {
        let red = Double((hex >> 16) & 0xFF) / 255.0
        let green = Double((hex >> 8) & 0xFF) / 255.0
        let blue = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: red, green: green, blue: blue, opacity: alpha)
    }
}

// MARK: - Phase

enum PrayerCountdownPhase: Equatable {
    /// Counting down to `next`. `previous` anchors the progress bar.
    case upcoming(next: PrayerScheduleSlot, previous: PrayerScheduleSlot?)
    /// Within 15 minutes after a prayer time.
    case arrived(current: PrayerScheduleSlot, next: PrayerScheduleSlot?)
    /// 15 to 45 minutes after a prayer time; shows the prayer that follows.
    case finished(finished: PrayerScheduleSlot, next: PrayerScheduleSlot?)
    case idle

    static let arrivedWindow: TimeInterval = 15 * 60
    static let finishedWindow: TimeInterval = 45 * 60

    static func resolve(schedule: [PrayerScheduleSlot], at date: Date) -> PrayerCountdownPhase {
        let sorted = schedule.sorted { $0.time < $1.time }
        guard sorted.isEmpty == false else { return .idle }

        if let current = sorted.last(where: { date >= $0.time && date < $0.time.addingTimeInterval(arrivedWindow) }) {
            return .arrived(current: current, next: sorted.first { $0.time > current.time })
        }

        if let finished = sorted.last(where: {
            date >= $0.time.addingTimeInterval(arrivedWindow) && date < $0.time.addingTimeInterval(finishedWindow)
        }) {
            return .finished(finished: finished, next: sorted.first { $0.time > finished.time })
        }

        let next = sorted.first { $0.time > date } ?? sorted[sorted.count - 1]
        let previous = sorted.last { $0.time <= date }
        return .upcoming(next: next, previous: previous)
    }

    /// Every instant at which `resolve` can change its answer.
    static func transitions(schedule: [PrayerScheduleSlot]) -> [Date] {
        schedule
            .flatMap { slot in
                [
                    slot.time,
                    slot.time.addingTimeInterval(arrivedWindow),
                    slot.time.addingTimeInterval(finishedWindow)
                ]
            }
            .sorted()
    }

    static func symbol(for key: String) -> String {
        switch key {
        case "Fajr": return "sunrise.fill"
        case "Dhuhr": return "sun.max.fill"
        case "Asr": return "sun.haze.fill"
        case "Maghrib": return "sunset.fill"
        case "Isha": return "moon.stars.fill"
        default: return "moon.stars.fill"
        }
    }
}
