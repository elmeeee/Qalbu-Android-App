//
//  PrayerNotificationWindow.swift
//  Saat
//
//  Multi-day prayer schedule used for local notifications and the Live Activity.
//  Each day is computed from its own date, so notifications exist for the whole
//  window even when the app has not been opened since the previous day.
//

import Foundation

struct PrayerNotificationWindow: Sendable {
    /// iOS keeps at most 64 pending local notifications per app. Five days of
    /// (5 prayers + imsak + 3 night divisions) stays well under that limit.
    static let dayCount = 5

    static let prayerKeys = ["Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"]

    var prayers: [PrayerEntry]
    var imsak: [PrayerEntry]
    var nights: [NightDivisionEntry]

    static func build(
        from now: Date,
        latitude: Double,
        longitude: Double,
        timezoneOffset: Double,
        method: PrayerCalculationMethod,
        calendar: Calendar = .current
    ) -> PrayerNotificationWindow {
        var prayers: [PrayerEntry] = []
        var imsak: [PrayerEntry] = []
        var nights: [NightDivisionEntry] = []

        for offset in 0..<dayCount {
            guard let day = calendar.date(byAdding: .day, value: offset, to: now) else { continue }
            let timings = LocalPrayerTimesCalculator.calculate(
                date: day,
                latitude: latitude,
                longitude: longitude,
                timezoneOffset: timezoneOffset,
                method: method
            )

            for key in prayerKeys {
                if let date = timings[key] {
                    prayers.append(PrayerEntry(name: key, date: date))
                }
            }
            if let date = timings["Imsak"] {
                imsak.append(PrayerEntry(name: "Imsak", date: date))
            }
            for kind in NightDivisionEntry.Kind.allCases {
                if let date = timings[kind.aladhanKey] {
                    nights.append(NightDivisionEntry(kind: kind, date: date))
                }
            }
        }

        return PrayerNotificationWindow(
            prayers: prayers.sorted { $0.date < $1.date },
            imsak: imsak,
            nights: nights
        )
    }
}

/// Inputs needed to recompute the prayer window without the network.
/// Persisted after every successful fetch so background refresh can reschedule
/// notifications while the app is closed.
struct PrayerScheduleSource: Codable, Sendable {
    let latitude: Double
    let longitude: Double
    let timezoneOffset: Double
    let method: PrayerCalculationMethod
    let savedAt: Date

    private static let storageKey = "prayer_schedule_source_v1"

    static func load(defaults: UserDefaults = .standard) -> PrayerScheduleSource? {
        guard let data = defaults.data(forKey: storageKey) else { return nil }
        return try? JSONDecoder().decode(PrayerScheduleSource.self, from: data)
    }

    func save(defaults: UserDefaults = .standard) {
        guard let data = try? JSONEncoder().encode(self) else { return }
        defaults.set(data, forKey: Self.storageKey)
    }
}
