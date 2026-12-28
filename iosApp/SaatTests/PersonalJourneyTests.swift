import Foundation
import Testing
@testable import Saat

struct PersonalJourneyTests {
    private func day(_ offset: Int) -> String {
        JourneyDates.key(Calendar.current.date(byAdding: .day, value: offset, to: Date())!)
    }

    @Test func onlyConfirmedEntriesChangeHome() {
        let period = JourneyRecord(kind: .period, start: day(-5), end: day(-2))
        var state = JourneyState(gender: .female, records: [period])
        #expect(state.active == nil)
        #expect(state.isTrackingPaused(on: day(-3)))
        state.records.append(JourneyRecord(kind: .period, start: day(0)))
        #expect(state.active?.kind == .period)
        #expect(state.active?.includes(day(1)) == false)
        #expect(state.trackingPaused)
        state.gender = .male
        #expect(state.active == nil)
        #expect(!state.trackingPaused)
    }

    @Test func pregnancyDoesNotPausePrayer() {
        let state = JourneyState(gender: .female,
            records: [JourneyRecord(kind: .pregnancy, start: day(-10))],
            pauseTracker: true, pauseReminders: true)
        #expect(!state.trackingPaused)
        #expect(!state.remindersPaused)
    }

    @Test func postpartumRequiresExplicitEntry() {
        let state = JourneyState(gender: .female,
            records: [JourneyRecord(kind: .postpartum, start: day(-2))],
            pauseTracker: true, pauseReminders: false)
        #expect(state.active?.kind == .postpartum)
        #expect(state.trackingPaused)
        #expect(!state.remindersPaused)
        #expect(state.isTrackingPaused(on: day(-1)))
        #expect(!state.isTrackingPaused(on: day(-3)))
    }
}
