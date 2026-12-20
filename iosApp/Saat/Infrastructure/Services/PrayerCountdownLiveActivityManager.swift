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
import WidgetKit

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
    /// Bump when the activity state layout changes. Older activities are ended once
    /// so a stale state never sits on screen without a countdown.
    private static let schemaVersion = 2
    private static let schemaKey = "live_prayer_countdown_schema"

    private var lastSchedule: [PrayerScheduleSlot] = []
    private var lastLocationName: String?

    private init() {}

    func setEnabled(_ enabled: Bool) async {
        UserDefaults.standard.set(enabled, forKey: Self.enabledKey)
        if enabled {
            await startOrUpdate(schedule: lastSchedule, locationName: lastLocationName)
        } else {
            await endActivity()
        }
    }

    /// Localized words for the widget, in the current app language.
    static func labels() -> PrayerActivityLabels {
        PrayerActivityLabels(
            nextTitle: AppCopy.t("live_countdown_next_prayer_title"),
            arrivedTitle: AppCopy.t("live_countdown_prayer_time_arrived"),
            finishedFormat: AppCopy.t("live_countdown_prayer_finished_format"),
            nextLabel: AppCopy.t("next_label"),
            nowLabel: AppCopy.t("reading_now"),
            atLabel: AppCopy.t("at_time")
        )
    }

    /// Builds schedule slots from prayer entries, sorted, with localized names.
    static func makeSchedule(from entries: [PrayerEntry], now: Date = Date()) -> [PrayerScheduleSlot] {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.dateFormat = "HH:mm"
        formatter.timeZone = .current

        return entries
            .filter { $0.date > now.addingTimeInterval(-tailAfterLastPrayer) }
            .sorted { $0.date < $1.date }
            .prefix(10)
            .map { entry in
                let key = "prayer_" + entry.name.lowercased()
                let localized = AppCopy.t(key)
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
        locationName: String?
    ) async {
        lastSchedule = schedule
        lastLocationName = locationName

        // Widget data remains available even when Live Activities are disabled.
        let snapshot = PrayerWidgetSnapshot(schedule: schedule, labels: Self.labels())
        let encoder = JSONEncoder()
        encoder.outputFormatting = [.sortedKeys]
        if let defaults = UserDefaults(suiteName: PrayerWidgetSnapshot.suite),
           let data = try? encoder.encode(snapshot),
           defaults.data(forKey: PrayerWidgetSnapshot.storageKey) != data {
            defaults.set(data, forKey: PrayerWidgetSnapshot.storageKey)
            WidgetCenter.shared.reloadTimelines(ofKind: PrayerWidgetSnapshot.kind)
        }

        if UserDefaults.standard.integer(forKey: Self.schemaKey) != Self.schemaVersion {
            await endActivity()
            UserDefaults.standard.set(Self.schemaVersion, forKey: Self.schemaKey)
        }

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
            labels: Self.labels()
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
