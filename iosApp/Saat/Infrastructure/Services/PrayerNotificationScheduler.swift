//
//  PrayerNotificationScheduler.swift
//  Saat
//
//  Created by Elmee on 25/04/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import Foundation
import OSLog
import UserNotifications
import SwiftUI

private let prayerNotifLog = Logger(subsystem: "co.kamy.Saat", category: "PrayerNotifications")

// MARK: - Notification Copy

private enum PrayerNotificationCopy {
    private static let timeFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.dateFormat = "HH:mm"
        formatter.timeZone = .current
        return formatter
    }()

    @MainActor
    static func title(for prayerName: String, at date: Date) -> String {
        let time = timeFormatter.string(from: date)
        let localizedPrayer = localizedPrayerName(prayerName)
        return AppLanguageManager.shared.localizeFormatted("prayer_notif_title", localizedPrayer, time)
    }

    @MainActor
    static func body(for prayerName: String) -> String {
        let lang = AppLanguageManager.shared
        switch prayerName {
        case "Fajr":
            return lang.localize("prayer_body_fajr")
        case "Dhuhr":
            return lang.localize("prayer_body_dhuhr")
        case "Asr":
            return lang.localize("prayer_body_asr")
        case "Maghrib":
            return lang.localize("prayer_body_maghrib")
        case "Isha":
            return lang.localize("prayer_body_isha")
        case "Imsak":
            return lang.localize("prayer_body_imsak")
        default:
            return lang.localizeFormatted("prayer_body_default", localizedPrayerName(prayerName))
        }
    }

    @MainActor
    private static func localizedPrayerName(_ name: String) -> String {
        let lang = AppLanguageManager.shared
        switch name.lowercased() {
        case "fajr", "subuh": return lang.localize("prayer_fajr")
        case "dhuhr", "dzuhur", "zohor": return lang.localize("prayer_dhuhr")
        case "asr", "ashar": return lang.localize("prayer_asr")
        case "maghrib": return lang.localize("prayer_maghrib")
        case "isha", "isya", "isyak": return lang.localize("prayer_isha")
        case "imsak": return lang.localize("prayer_imsak")
        default: return name
        }
    }
}

// MARK: - Night Division

struct NightDivisionEntry: Sendable {
    enum Kind: String, CaseIterable, Sendable {
        case midnight = "Midnight"
        case firstThird = "Firstthird"
        case lastThird = "Lastthird"

        var aladhanKey: String { rawValue }

        @MainActor
        var notificationTitle: String {
            let lang = AppLanguageManager.shared
            switch self {
            case .midnight: return lang.localize("night_midnight_title")
            case .firstThird: return lang.localize("night_first_third_title")
            case .lastThird: return lang.localize("night_last_third_title")
            }
        }

        @MainActor
        var notificationBody: String {
            let lang = AppLanguageManager.shared
            switch self {
            case .midnight: return lang.localize("night_midnight_body")
            case .firstThird: return lang.localize("night_first_third_body")
            case .lastThird: return lang.localize("night_last_third_body")
            }
        }
    }

    let kind: Kind
    let date: Date
}

// MARK: - Scheduler

@MainActor
final class PrayerNotificationScheduler {
    private let notificationCenter = UNUserNotificationCenter.current()
    private let prayerPrefix = "Saat.prayer"
    private let nightPrefix = "Saat.night"

    private var lastTask: Task<Void, Never>? = nil
    private var currentTaskID: UUID = UUID()

    // MARK: - Authorization

    func requestAuthorizationIfNeeded() async -> Bool {
        let settings = await notificationCenter.notificationSettings()
        switch settings.authorizationStatus {
        case .authorized, .provisional, .ephemeral:
            return true
        case .denied:
            return false
        case .notDetermined:
            do {
                return try await notificationCenter.requestAuthorization(options: [.alert, .sound, .badge])
            } catch {
                prayerNotifLog.error("Failed requesting notification auth: \(error.localizedDescription, privacy: .public)")
                return false
            }
        @unknown default:
            return false
        }
    }

    // MARK: - Schedule

    func schedule(
        window: PrayerNotificationWindow,
        options: PrayerNotificationPreferences.ScheduleOptions
    ) async {
        var effectiveOptions = options
        if PersonalJourneyStore.shared.state.remindersPaused {
            effectiveOptions.adzanEnabled = false
            effectiveOptions.imsakEnabled = false
            effectiveOptions.midnightEnabled = false
            effectiveOptions.firstThirdEnabled = false
            effectiveOptions.lastThirdEnabled = false
        }
        let myID = UUID()
        currentTaskID = myID
        
        let previousTask = lastTask
        let newTask = Task { @MainActor in
            _ = await previousTask?.result
            
            guard currentTaskID == myID else {
                return
            }
            
            await performSchedule(window: window, options: effectiveOptions)
        }
        lastTask = newTask
        await newTask.value
    }

    private func performSchedule(
        window: PrayerNotificationWindow,
        options: PrayerNotificationPreferences.ScheduleOptions
    ) async {
        guard await requestAuthorizationIfNeeded() else {
            return
        }

        await cancelPreviousNotifications()

        let now = Date()
        var soundCache: [String: UNNotificationSound] = [:]

        func adhanSound(_ name: String) async -> UNNotificationSound {
            if let cached = soundCache[name] { return cached }
            let resolved = await PrayerNotificationSoundProvider.sound(forAdhanNamed: name)
            soundCache[name] = resolved
            return resolved
        }

        if options.adzanEnabled {
            for prayer in window.prayers where prayer.date > now {
                let enabledForThisPrayer: Bool = switch prayer.name {
                case "Fajr": options.fajrEnabled
                case "Dhuhr": options.dhuhrEnabled
                case "Asr": options.asrEnabled
                case "Maghrib": options.maghribEnabled
                case "Isha": options.ishaEnabled
                default: true
                }
                guard enabledForThisPrayer else { continue }

                let soundName: String
                if prayer.name == "Fajr" {
                    soundName = UserDefaults.standard.string(forKey: "selected_adhan_fajr_sound") ?? "adhan_fajr_ust_bilal_attaki"
                } else {
                    soundName = UserDefaults.standard.string(forKey: "selected_adhan_sound") ?? "adhan_ust_daeng_syawal_indonesia"
                }

                let notifId = "\(prayerPrefix).\(prayer.name).\(Int(prayer.date.timeIntervalSince1970))"
                await addLocalNotification(
                    identifier: notifId,
                    fireDate: prayer.date,
                    title: PrayerNotificationCopy.title(for: prayer.name, at: prayer.date),
                    body: PrayerNotificationCopy.body(for: prayer.name),
                    sound: await adhanSound(soundName)
                )
            }
        }

        if options.imsakEnabled {
            for imsak in window.imsak where imsak.date > now {
                let notifId = "\(prayerPrefix).Imsak.\(Int(imsak.date.timeIntervalSince1970))"
                await addLocalNotification(
                    identifier: notifId,
                    fireDate: imsak.date,
                    title: PrayerNotificationCopy.title(for: "Imsak", at: imsak.date),
                    body: PrayerNotificationCopy.body(for: "Imsak"),
                    sound: .default
                )
            }
        }

        for division in window.nights where division.date > now {
            let enabled: Bool = switch division.kind {
            case .midnight: options.midnightEnabled
            case .firstThird: options.firstThirdEnabled
            case .lastThird: options.lastThirdEnabled
            }
            guard enabled else { continue }

            let id = "\(nightPrefix).\(division.kind.rawValue).\(Int(division.date.timeIntervalSince1970))"
            await addLocalNotification(
                identifier: id,
                fireDate: division.date,
                title: division.kind.notificationTitle,
                body: division.kind.notificationBody,
                sound: .default
            )
        }
    }

    // MARK: - Cancellation

    private func cancelPreviousNotifications() async {
        let pending = await notificationCenter.pendingNotificationRequests()
        let toCancel = pending.map(\.identifier).filter {
            $0.hasPrefix(prayerPrefix) || $0.hasPrefix(nightPrefix)
        }
        if toCancel.isEmpty == false {
            notificationCenter.removePendingNotificationRequests(withIdentifiers: toCancel)
        }
    }

    // MARK: - UNNotification

    private func addLocalNotification(
        identifier: String,
        fireDate: Date,
        title: String,
        body: String,
        sound: UNNotificationSound
    ) async {
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = sound
        content.threadIdentifier = "prayer"

        var comps = Calendar.current.dateComponents(
            [.year, .month, .day, .hour, .minute],
            from: fireDate
        )
        comps.calendar = Calendar.current
        comps.timeZone = TimeZone.current
        comps.second = 0

        let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
        let request = UNNotificationRequest(identifier: identifier, content: content, trigger: trigger)

        do {
            try await notificationCenter.add(request)
            prayerNotifLog.info("Scheduled notification for \(identifier, privacy: .public) at \(fireDate, privacy: .public)")
        } catch {
            prayerNotifLog.error("Failed scheduling \(identifier, privacy: .public): \(error.localizedDescription, privacy: .public)")
        }
    }
}
