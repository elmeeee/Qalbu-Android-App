//
//  PrayerBackgroundRefresh.swift
//  Saat
//
//  Keeps the 5-day prayer notification window filled while the app stays closed.
//  Uses the schedule source saved on the last successful fetch, so no network
//  call is needed in the background.
//

import BackgroundTasks
import Foundation

enum PrayerBackgroundRefresh {
    static let taskIdentifier = "my.elmee.Saat.prayerNotificationRefresh"
    private static let minimumInterval: TimeInterval = 6 * 60 * 60

    /// Call once during app launch, before the first scene connects.
    static func register() {
        BGTaskScheduler.shared.register(forTaskWithIdentifier: taskIdentifier, using: nil) { task in
            guard let refreshTask = task as? BGAppRefreshTask else {
                task.setTaskCompleted(success: false)
                return
            }
            handle(refreshTask)
        }
    }

    /// Submits the next refresh request. Call when the app moves to the background.
    static func scheduleNext() {
        let request = BGAppRefreshTaskRequest(identifier: taskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: minimumInterval)
        try? BGTaskScheduler.shared.submit(request)
    }

    private static func handle(_ task: BGAppRefreshTask) {
        scheduleNext()
        // BGAppRefreshTask is not Sendable. The box only carries it back to complete the task.
        let box = BackgroundTaskBox(task: task)
        let work = Task { @MainActor in
            let success = await rescheduleFromSavedSource()
            box.task.setTaskCompleted(success: success)
        }
        task.expirationHandler = {
            work.cancel()
        }
    }

    private struct BackgroundTaskBox: @unchecked Sendable {
        let task: BGAppRefreshTask
    }

    @MainActor
    static func rescheduleFromSavedSource() async -> Bool {
        guard let source = PrayerScheduleSource.load() else { return false }
        let window = PrayerNotificationWindow.build(
            from: Date(),
            latitude: source.latitude,
            longitude: source.longitude,
            timezoneOffset: source.timezoneOffset,
            method: source.method
        )
        await PrayerNotificationScheduler().schedule(
            window: window,
            options: PrayerNotificationPreferences.scheduleOptions()
        )
        return true
    }
}
