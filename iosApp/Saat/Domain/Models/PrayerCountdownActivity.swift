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
        public let labels: PrayerActivityLabels

        public init(
            nextPrayerName: String,
            nextPrayerTimeFormatted: String,
            targetDate: Date,
            currentPrayerName: String,
            isApproaching: Bool = false,
            locationName: String? = nil,
            schedule: [PrayerScheduleSlot] = [],
            labels: PrayerActivityLabels
        ) {
            self.nextPrayerName = nextPrayerName
            self.nextPrayerTimeFormatted = nextPrayerTimeFormatted
            self.targetDate = targetDate
            self.currentPrayerName = currentPrayerName
            self.isApproaching = isApproaching
            self.locationName = locationName
            self.schedule = schedule
            self.labels = labels
        }
    }
}

/// Localized words the widget needs. Computed in the app, because the widget
/// extension does not ship the shared strings module.
public struct PrayerActivityLabels: Codable, Hashable, Sendable {
    public let nextTitle: String
    public let arrivedTitle: String
    /// Contains "%1$s" where the prayer name goes.
    public let finishedFormat: String
    public let nextLabel: String
    public let nowLabel: String
    public let atLabel: String

    public init(nextTitle: String, arrivedTitle: String, finishedFormat: String, nextLabel: String, nowLabel: String, atLabel: String) {
        self.nextTitle = nextTitle
        self.arrivedTitle = arrivedTitle
        self.finishedFormat = finishedFormat
        self.nextLabel = nextLabel
        self.nowLabel = nowLabel
        self.atLabel = atLabel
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

/// Public prayer times shared with the home screen widget. No location is stored.
struct PrayerWidgetSnapshot: Codable, Equatable {
    static let suite = "group.co.kamy.Saat"
    static let storageKey = "prayer_widget_snapshot_v1"
    static let kind = "SaatPrayerTimes"
    let schedule: [PrayerScheduleSlot]
    let labels: PrayerActivityLabels
}
