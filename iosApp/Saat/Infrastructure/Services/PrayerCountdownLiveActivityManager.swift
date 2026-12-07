//
//  PrayerCountdownLiveActivityManager.swift
//  Saat
//
//  Created by Sufiandy Elmy on 09/10/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import ActivityKit
import Foundation
import OSLog

/// Owns the Live Prayer Countdown activity.
///
/// The activity carries the full prayer schedule (today and tomorrow). The widget
/// advances through the phases itself, so this manager only needs to push an
/// update when the schedule changes: a new day, a new location, or a new
/// calculation method.
@MainActor
final class PrayerCountdownLiveActivityManager {
    static let shared = PrayerCountdownLiveActivityManager()
    static let enabledKey = "live_prayer_countdown_enabled"

    /// How long after the last prayer time the activity stays marked as current.
    private static let tailAfterLastPrayer: TimeInterval = 45 * 60

    private let logger = Logger(subsystem: "co.kamy.Saat", category: "PrayerCountdownLiveActivity")
    private var lastSchedule: [PrayerScheduleSlot] = []
    private var lastLocationName: String?
    private var lastIsEnglish = false

    private init() {}

    func setEnabled(_ enabled: Bool) async {
        UserDefaults.standard.set(enabled, forKey: Self.enabledKey)
        if enabled {
            await startOrUpdate(schedule: lastSchedule, locationName: lastLocationName, isEnglish: lastIsEnglish)
        } else {
            await endActivity()
        }
    }

    /// Builds schedule slots from prayer entries, sorted, with localized names.
    static func makeSchedule(from entries: [PrayerEntry], now: Date = Date()) -> [PrayerScheduleSlot] {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.dateFormat = "HH:mm"
        formatter.timeZone = .current

        let lang = AppLanguageManager.shared
        return entries
            .filter { $0.date > now.addingTimeInterval(-tailAfterLastPrayer) }
            .sorted { $0.date < $1.date }
            .prefix(10)
            .map { entry in
                let key = "prayer_" + entry.name.lowercased()
                let localized = lang.localize(key)
                return PrayerScheduleSlot(
                    key: entry.name,
                    name: localized == key ? entry.name : localized,
                    time: entry.date,
                    timeFormatted: formatter.string(from: entry.date)
                )
            }
    }

    /// Starts the activity, or updates it when the schedule differs from the running one.
    func startOrUpdate(
        schedule: [PrayerScheduleSlot],
        locationName: String?,
        isEnglish: Bool
    ) async {
        lastSchedule = schedule
        lastLocationName = locationName
        lastIsEnglish = isEnglish

        if UserDefaults.standard.object(forKey: Self.enabledKey) == nil {
            UserDefaults.standard.set(true, forKey: Self.enabledKey)
        }

        guard UserDefaults.standard.bool(forKey: Self.enabledKey) else {
            await endActivity()
            return
        }

        guard let last = schedule.last, last.time.addingTimeInterval(Self.tailAfterLastPrayer) > Date() else {
            await endActivity()
            return
        }

        guard ActivityAuthorizationInfo().areActivitiesEnabled else { return }

        let now = Date()
        let next = schedule.first { $0.time > now } ?? schedule[0]
        let current = schedule.last { $0.time <= now }

        let state = PrayerCountdownAttributes.ContentState(
            nextPrayerName: next.name,
            nextPrayerTimeFormatted: next.timeFormatted,
            targetDate: next.time,
            currentPrayerName: current?.name ?? next.name,
            isApproaching: next.time.timeIntervalSince(now) < 1800,
            locationName: locationName,
            schedule: schedule,
            isEnglish: isEnglish
        )
        let content = ActivityContent(
            state: state,
            staleDate: last.time.addingTimeInterval(Self.tailAfterLastPrayer)
        )

        if let activity = Activity<PrayerCountdownAttributes>.activities.first {
            guard activity.content.state != state else { return }
            await activity.update(content)
            return
        }

        do {
            _ = try Activity.request(
                attributes: PrayerCountdownAttributes(),
                content: content,
                pushType: nil
            )
        } catch {
            logger.error("Failed to start prayer Live Activity: \(error.localizedDescription, privacy: .public)")
        }
    }

    /// End the Live Activity.
    func endActivity() async {
        for activity in Activity<PrayerCountdownAttributes>.activities {
            await activity.end(nil, dismissalPolicy: .immediate)
        }
    }
}
