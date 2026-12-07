//
//  PrayerNotificationWindowTests.swift
//  SaatTests
//

import Foundation
import Testing
@testable import Saat

struct PrayerNotificationWindowTests {

    private let jakarta = (lat: -6.2088, lon: 106.8456, tz: 7.0)

    @Test func windowCoversEveryDayInTheHorizon() {
        let now = Date()
        let window = PrayerNotificationWindow.build(
            from: now,
            latitude: jakarta.lat,
            longitude: jakarta.lon,
            timezoneOffset: jakarta.tz,
            method: .kemenag
        )

        #expect(window.prayers.count == PrayerNotificationWindow.dayCount * 5)
        #expect(window.imsak.count == PrayerNotificationWindow.dayCount)
        #expect(window.nights.count == PrayerNotificationWindow.dayCount * 3)
        #expect(zip(window.prayers, window.prayers.dropFirst()).allSatisfy { $0.date <= $1.date })
    }

    @Test func eachDayUsesItsOwnDate() {
        let window = PrayerNotificationWindow.build(
            from: Date(),
            latitude: jakarta.lat,
            longitude: jakarta.lon,
            timezoneOffset: jakarta.tz,
            method: .kemenag
        )
        let fajrTimes = window.prayers.filter { $0.name == "Fajr" }.map(\.date)
        #expect(Set(fajrTimes).count == PrayerNotificationWindow.dayCount)
    }

    @Test func scheduleSourceRoundTrips() throws {
        let suite = "PrayerScheduleSourceTests"
        let defaults = UserDefaults(suiteName: suite)!
        defaults.removePersistentDomain(forName: suite)

        #expect(PrayerScheduleSource.load(defaults: defaults) == nil)

        PrayerScheduleSource(
            latitude: jakarta.lat,
            longitude: jakarta.lon,
            timezoneOffset: jakarta.tz,
            method: .kemenag,
            savedAt: Date(timeIntervalSince1970: 1_800_000_000)
        )
        .save(defaults: defaults)

        let loaded = try #require(PrayerScheduleSource.load(defaults: defaults))
        #expect(loaded.latitude == jakarta.lat)
        #expect(loaded.method == .kemenag)
    }
}
