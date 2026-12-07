//
//  PrayerCountdownActivity.swift
//  Saat
//
//  Created by Sufiandy Elmy on 09/10/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import ActivityKit
import Foundation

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
