import Foundation
import Combine
internal import UIKit

enum JourneyGender: String, Codable, CaseIterable {
    case unspecified, male, female
}

enum JourneyKind: String, Codable, CaseIterable, Identifiable {
    case period, pregnancy, postpartum
    var id: String { rawValue }
    var nameKey: String { rawValue }
    var journeyIcon: String {
        switch self {
        case .period: return "saat_haid_active"
        case .pregnancy: return "saat_kehamilan_active"
        case .postpartum: return "saat_nifas_active"
        }
    }
    var label: String {
        switch self {
        case .period: return "periodGuide"
        case .pregnancy: return "pregnancy"
        case .postpartum: return "postpartumGuide"
        }
    }
    var image: String {
        switch self {
        case .period: return "JourneyPeriod"
        case .pregnancy: return "JourneyPregnancy"
        case .postpartum: return "JourneyPostpartum"
        }
    }
}

enum JourneyDates {
    static func key(_ date: Date) -> String {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.calendar = Calendar(identifier: .gregorian)
        f.dateFormat = "yyyy-MM-dd"
        return f.string(from: date)
    }
    static func date(_ key: String) -> Date? {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.calendar = Calendar(identifier: .gregorian)
        f.dateFormat = "yyyy-MM-dd"
        f.isLenient = false
        return f.date(from: key)
    }
    static func days(_ a: String, _ b: String) -> Int {
        guard let start = date(a), let end = date(b) else { return 0 }
        return Calendar.current.dateComponents([.day], from: start, to: end).day ?? 0
    }
}

struct JourneyRecord: Codable, Identifiable {
    var id = UUID()
    var kind: JourneyKind
    var start: String
    var end: String?
    var due: String?
    var note: String? = nil
    var symptoms: [String]? = nil

    func includes(_ day: String) -> Bool {
        day >= start && day <= (end ?? JourneyDates.key(Date()))
    }
    @MainActor var subtitle: String {
        if kind == .pregnancy {
            guard let due else { return JourneyWords.text("pregnancy") }
            let elapsed = max(0, 280 - JourneyDates.days(JourneyDates.key(Date()), due))
            return JourneyWords.text("week") + " \(elapsed / 7)"
        }
        let days = max(0, JourneyDates.days(start, JourneyDates.key(Date())))
        return JourneyWords.text("day") + " \(days + 1)"
    }
}

struct JourneyState: Codable {
    var gender: JourneyGender = .unspecified
    var records: [JourneyRecord] = []
    var pauseTracker = true
    var pauseReminders = false
    var profilePromptCompleted: Bool? = nil

    var needsProfilePrompt: Bool {
        !(profilePromptCompleted ?? (gender != .unspecified || !records.isEmpty))
    }

    var active: JourneyRecord? {
        guard gender == .female else { return nil }
        let today = JourneyDates.key(Date())
        return records.first { $0.end == nil && $0.start <= today }
    }
    func isTrackingPaused(on day: String) -> Bool {
        pauseTracker && gender == .female && records.contains {
            ($0.kind == .period || $0.kind == .postpartum) && $0.includes(day)
        }
    }
    var trackingPaused: Bool {
        pauseTracker && (active?.kind == .period || active?.kind == .postpartum)
    }
    var remindersPaused: Bool {
        pauseReminders && (active?.kind == .period || active?.kind == .postpartum)
    }
}

@MainActor
final class PersonalJourneyStore: ObservableObject {
    static let shared = PersonalJourneyStore()
    @Published private(set) var state = JourneyState()
    @Published private(set) var today = JourneyDates.key(Date())
    private let file: URL
    private var timer: Timer?
    private var foreground: AnyCancellable?

    private init() {
        let base = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask)[0]
        file = base.appendingPathComponent("PersonalJourney", isDirectory: true).appendingPathComponent("state.json")
        if let data = try? Data(contentsOf: file),
           let decoded = try? JSONDecoder().decode(JourneyState.self, from: data) {
            state = decoded
        }
        foreground = NotificationCenter.default.publisher(for: UIApplication.didBecomeActiveNotification)
            .sink { [weak self] _ in
                Task { @MainActor in self?.refreshDay() }
            }
        scheduleMidnight()
    }

    private func scheduleMidnight() {
        timer?.invalidate()
        guard let next = Calendar.current.nextDate(after: Date(), matching: DateComponents(hour: 0, minute: 0, second: 1), matchingPolicy: .nextTime) else { return }
        timer = Timer.scheduledTimer(withTimeInterval: max(1, next.timeIntervalSinceNow), repeats: false) { [weak self] _ in
            Task { @MainActor in self?.refreshDay() }
        }
    }
    private func refreshDay() {
        let day = JourneyDates.key(Date())
        if day != today {
            today = day
            PrayerNotificationPreferences.notifyDidChange()
        }
        scheduleMidnight()
    }
    private func save(_ value: JourneyState) {
        do {
            let dir = file.deletingLastPathComponent()
            try FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true,
                attributes: [.protectionKey: FileProtectionType.completeUntilFirstUserAuthentication])
            var resource = URLResourceValues()
            resource.isExcludedFromBackup = true
            var directory = dir
            try directory.setResourceValues(resource)
            let data = try JSONEncoder().encode(value)
            try data.write(to: file, options: [.atomic, .completeFileProtectionUntilFirstUserAuthentication])
            state = value
            PrayerNotificationPreferences.notifyDidChange()
        } catch {
            // Keep the previous state when the private file cannot be written.
        }
    }
    func setGender(_ gender: JourneyGender, completePrompt: Bool = true) {
        var value = state
        value.gender = gender
        value.profilePromptCompleted = completePrompt
        save(value)
    }
    func setPreferences(tracker: Bool, reminders: Bool) {
        var value = state
        value.pauseTracker = tracker
        value.pauseReminders = reminders
        save(value)
    }
    @discardableResult
    func put(_ record: JourneyRecord) -> Bool {
        guard state.gender == .female, record.start <= today,
              record.end.map({ $0 >= record.start && $0 <= today }) ?? true,
              record.kind != .pregnancy || (record.due.map { $0 >= (Calendar.current.date(byAdding: .day, value: -30, to: JourneyDates.date(record.start) ?? Date()).map(JourneyDates.key) ?? record.start) } ?? true) else { return false }
        let others = state.records.filter { $0.id != record.id }
        guard !others.contains(where: { $0.start <= (record.end ?? "9999-12-31") && ($0.end ?? "9999-12-31") >= record.start }) else { return false }
        var value = state
        value.records = others + [record]
        save(value)
        return state.records.contains { $0.id == record.id && $0.start == record.start }
    }
    @discardableResult
    func transition(_ record: JourneyRecord) -> Bool {
        guard state.gender == .female, let current = state.active,
              current.kind != record.kind, record.start > current.start, record.start <= today,
              let date = JourneyDates.date(record.start),
              let previous = Calendar.current.date(byAdding: .day, value: -1, to: date) else { return false }
        var value = state
        value.records.removeAll { $0.id == record.id }
        guard let index = value.records.firstIndex(where: { $0.id == current.id }) else { return false }
        value.records[index].end = JourneyDates.key(previous)
        guard !value.records.contains(where: {
            $0.start <= (record.end ?? "9999-12-31") && ($0.end ?? "9999-12-31") >= record.start
        }) else { return false }
        value.records.append(record)
        save(value)
        return state.records.contains { $0.id == record.id }
    }
    func finish(_ id: UUID) {
        var value = state
        if let i = value.records.firstIndex(where: { $0.id == id && $0.end == nil }) {
            value.records[i].end = today
            save(value)
        }
    }
    @discardableResult
    func recordBirth(_ id: UUID, day: String) -> Bool {
        guard let pregnancy = state.records.first(where: { $0.id == id && $0.kind == .pregnancy && $0.end == nil }),
              day >= pregnancy.start, day <= today else { return false }
        var value = state
        value.records.removeAll { $0.id == id }
        guard !value.records.contains(where: { ($0.end ?? "9999-12-31") >= day }) else { return false }
        if day > pregnancy.start, let date = JourneyDates.date(day),
           let previous = Calendar.current.date(byAdding: .day, value: -1, to: date) {
            var closed = pregnancy
            closed.end = JourneyDates.key(previous)
            value.records.append(closed)
        }
        value.records.append(JourneyRecord(kind: .postpartum, start: day))
        save(value)
        return state.active?.kind == .postpartum
    }
    func remove(_ id: UUID) {
        var value = state
        value.records.removeAll { $0.id == id }
        save(value)
    }
    func clear() {
        var value = state
        value.records = []
        save(value)
    }
}
