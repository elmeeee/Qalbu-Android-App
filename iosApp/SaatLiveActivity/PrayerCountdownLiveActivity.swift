//
//  PrayerCountdownLiveActivity.swift
//  SaatLiveActivity
//
//  Live Activity for the next prayer. Lock Screen and Dynamic Island both read
//  the same phase (countdown, "time for prayer", "prayer finished"), resolved
//  from the schedule in the activity state. Transitions happen inside the widget,
//  so the card moves to the next prayer without the app running.
//

import ActivityKit
import SwiftUI
import WidgetKit

struct PrayerCountdownLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: PrayerCountdownAttributes.self) { context in
            PrayerLockScreenBanner(state: context.state)
                .activityBackgroundTint(Color.clear)
                .activitySystemActionForegroundColor(PrayerPalette.cream)
        } dynamicIsland: { context in
            DynamicIsland {
                DynamicIslandExpandedRegion(.leading) {
                    PrayerPhaseReader(state: context.state) { copy in
                        VStack(alignment: .leading, spacing: 2) {
                            Image(systemName: copy.symbol)
                                .font(.system(size: 16, weight: .semibold))
                                .foregroundStyle(PrayerPalette.gold)
                            Text(copy.headline)
                                .font(.system(size: 15, weight: .bold, design: .rounded))
                                .foregroundStyle(PrayerPalette.cream)
                                .lineLimit(1)
                                .minimumScaleFactor(0.7)
                        }
                        .padding(.leading, 4)
                    }
                }

                DynamicIslandExpandedRegion(.trailing) {
                    PrayerPhaseReader(state: context.state) { copy in
                        VStack(alignment: .trailing, spacing: 2) {
                            if let countdown = copy.countdown {
                                Text(timerInterval: countdown, countsDown: true)
                                    .font(.system(size: 20, weight: .semibold, design: .rounded))
                                    .monospacedDigit()
                                    .foregroundStyle(PrayerPalette.cream)
                                    .multilineTextAlignment(.trailing)
                                    .frame(maxWidth: 96, alignment: .trailing)
                            } else {
                                Text(copy.subtitle)
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundStyle(PrayerPalette.gold)
                                    .lineLimit(1)
                            }
                            Text(copy.title)
                                .font(.system(size: 10, weight: .semibold))
                                .foregroundStyle(PrayerPalette.cream.opacity(0.65))
                                .lineLimit(1)
                        }
                        .padding(.trailing, 4)
                    }
                }

                DynamicIslandExpandedRegion(.bottom) {
                    PrayerPhaseReader(state: context.state) { copy in
                        VStack(spacing: 6) {
                            if let progress = copy.progress {
                                PrayerProgressBar(range: progress)
                            }
                            HStack {
                                Text(copy.subtitle)
                                    .font(.system(size: 12, weight: .medium))
                                    .foregroundStyle(PrayerPalette.cream.opacity(0.75))
                                Spacer()
                                Text("SĀAT")
                                    .font(.system(size: 10, weight: .heavy))
                                    .tracking(1.2)
                                    .foregroundStyle(PrayerPalette.gold.opacity(0.9))
                            }
                        }
                        .padding(.horizontal, 4)
                    }
                }
            } compactLeading: {
                PrayerPhaseReader(state: context.state) { copy in
                    Image(systemName: copy.symbol)
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(PrayerPalette.gold)
                }
            } compactTrailing: {
                PrayerPhaseReader(state: context.state) { copy in
                    if let countdown = copy.countdown {
                        Text(timerInterval: countdown, countsDown: true)
                            .font(.system(size: 13, weight: .semibold, design: .rounded))
                            .monospacedDigit()
                            .foregroundStyle(PrayerPalette.cream)
                            .frame(width: 52)
                            .minimumScaleFactor(0.6)
                    } else {
                        Text(copy.headline)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundStyle(PrayerPalette.gold)
                            .lineLimit(1)
                    }
                }
            } minimal: {
                PrayerPhaseReader(state: context.state) { copy in
                    Image(systemName: copy.symbol)
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(PrayerPalette.gold)
                }
            }
            .keylineTint(PrayerPalette.gold)
        }
    }
}

// MARK: - Palette

private enum PrayerPalette {
    static let emerald = Color(hex: 0x064E3B)
    static let emeraldLight = Color(hex: 0x0B5A45)
    static let deep = Color(hex: 0x022C22)
    static let gold = Color(hex: 0xD4A017)
    static let cream = Color(hex: 0xF7F1E1)
}

// MARK: - Copy

/// What a single phase looks like, resolved for the current language.
struct PrayerPhaseCopy {
    let title: String
    let headline: String
    let subtitle: String
    let symbol: String
    let countdown: ClosedRange<Date>?
    let progress: ClosedRange<Date>?

    init(phase: PrayerCountdownPhase, labels: PrayerActivityLabels, now: Date) {
        switch phase {
        case let .upcoming(next, previous):
            title = labels.nextTitle
            headline = next.name
            subtitle = "\(labels.atLabel) \(next.timeFormatted)"
            symbol = PrayerCountdownPhase.symbol(for: next.key)
            countdown = now...max(now, next.time)
            if let previous, next.time > previous.time {
                progress = previous.time...next.time
            } else {
                progress = nil
            }

        case let .arrived(current, _):
            title = labels.arrivedTitle
            headline = current.name
            subtitle = "\(labels.nowLabel) · \(current.timeFormatted)"
            symbol = "bell.fill"
            countdown = nil
            progress = nil

        case let .finished(finished, next):
            title = labels.finishedFormat.replacingOccurrences(of: "%1$s", with: finished.name)
            headline = next?.name ?? finished.name
            subtitle = next.map { "\(labels.nextLabel) · \($0.timeFormatted)" } ?? ""
            symbol = "checkmark.seal.fill"
            countdown = next.map { now...max(now, $0.time) }
            if let next, next.time > finished.time {
                progress = finished.time...next.time
            } else {
                progress = nil
            }

        case .idle:
            title = "SĀAT"
            headline = "—"
            subtitle = ""
            symbol = "moon.stars.fill"
            countdown = nil
            progress = nil
        }
    }
}

/// Re-renders at phase transitions without a periodic background update.
private struct PrayerPhaseReader<Content: View>: View {
    let state: PrayerCountdownAttributes.ContentState
    @ViewBuilder let content: (PrayerPhaseCopy) -> Content

    var body: some View {
        let now = Date()
        let transitions = PrayerCountdownPhase.transitions(schedule: state.schedule, after: now)
        if transitions.isEmpty {
            PhaseTimeline(state: state, schedule: .explicit([now]), content: content)
        } else {
            PhaseTimeline(state: state, schedule: .explicit(transitions), content: content)
        }
    }
}

private struct PhaseTimeline<Schedule: TimelineSchedule, Content: View>: View {
    let state: PrayerCountdownAttributes.ContentState
    let schedule: Schedule
    @ViewBuilder let content: (PrayerPhaseCopy) -> Content

    var body: some View {
        TimelineView(schedule) { timeline in
            content(
                PrayerPhaseCopy(
                    phase: PrayerCountdownPhase.resolve(schedule: state.schedule, at: timeline.date),
                    labels: state.labels,
                    now: timeline.date
                )
            )
        }
    }
}

// MARK: - Lock Screen

private struct PrayerLockScreenBanner: View {
    let state: PrayerCountdownAttributes.ContentState

    var body: some View {
        PrayerPhaseReader(state: state) { copy in
            VStack(alignment: .leading, spacing: 14) {
                HStack(alignment: .center, spacing: 14) {
                    ZStack {
                        Circle()
                            .fill(PrayerPalette.gold.opacity(0.16))
                            .frame(width: 54, height: 54)
                        Image(systemName: copy.symbol)
                            .font(.system(size: 22, weight: .semibold))
                            .foregroundStyle(PrayerPalette.gold)
                    }

                    VStack(alignment: .leading, spacing: 3) {
                        Text(copy.title.uppercased())
                            .font(.system(size: 11, weight: .bold))
                            .tracking(0.9)
                            .foregroundStyle(PrayerPalette.gold)
                            .lineLimit(1)
                        Text(copy.headline)
                            .font(.system(size: 26, weight: .bold, design: .rounded))
                            .foregroundStyle(PrayerPalette.cream)
                            .lineLimit(1)
                            .minimumScaleFactor(0.7)
                        Text(copy.subtitle)
                            .font(.system(size: 13, weight: .medium))
                            .foregroundStyle(PrayerPalette.cream.opacity(0.72))
                            .lineLimit(1)
                    }

                    Spacer(minLength: 8)

                    if let countdown = copy.countdown {
                        Text(timerInterval: countdown, countsDown: true)
                            .font(.system(size: 28, weight: .semibold, design: .rounded))
                            .monospacedDigit()
                            .foregroundStyle(PrayerPalette.cream)
                            .multilineTextAlignment(.trailing)
                            .lineLimit(1)
                            .minimumScaleFactor(0.6)
                    }
                }

                if let progress = copy.progress {
                    PrayerProgressBar(range: progress)
                }
            }
            .padding(.horizontal, 18)
            .padding(.vertical, 16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                LinearGradient(
                    colors: [PrayerPalette.emeraldLight, PrayerPalette.emerald, PrayerPalette.deep],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                ),
                in: RoundedRectangle(cornerRadius: 24, style: .continuous)
            )
        }
    }
}

// MARK: - Progress

/// Linear bar that fills between the previous prayer and the next one.
private struct PrayerProgressBar: View {
    let range: ClosedRange<Date>

    var body: some View {
        ProgressView(timerInterval: range, countsDown: false) {
            EmptyView()
        } currentValueLabel: {
            EmptyView()
        }
        .progressViewStyle(.linear)
        .tint(PrayerPalette.gold)
    }
}

// Home screen widget uses the same schedule as the Live Activity.
private struct PrayerHomeEntry: TimelineEntry {
    let date: Date
    let snapshot: PrayerWidgetSnapshot?

    var next: PrayerScheduleSlot? {
        snapshot?.schedule.first { $0.time > date }
    }
}

private struct PrayerHomeProvider: TimelineProvider {
    private func snapshot() -> PrayerWidgetSnapshot? {
        guard let data = UserDefaults(suiteName: PrayerWidgetSnapshot.suite)?
            .data(forKey: PrayerWidgetSnapshot.storageKey) else { return nil }
        return try? JSONDecoder().decode(PrayerWidgetSnapshot.self, from: data)
    }

    func placeholder(in context: Context) -> PrayerHomeEntry {
        PrayerHomeEntry(date: Date(), snapshot: nil)
    }

    func getSnapshot(in context: Context, completion: @escaping (PrayerHomeEntry) -> Void) {
        completion(PrayerHomeEntry(date: Date(), snapshot: snapshot()))
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<PrayerHomeEntry>) -> Void) {
        let now = Date()
        let data = snapshot()
        let dates = Set(data?.schedule.map(\.time).filter { $0 > now } ?? []).sorted()
        let entries = ([now] + dates).map { PrayerHomeEntry(date: $0, snapshot: data) }
        // The last entry has no next prayer and prompts the user to open the app.
        completion(Timeline(entries: entries, policy: .never))
    }
}

private struct PrayerHomeWidgetView: View {
    let entry: PrayerHomeEntry
    @Environment(\.widgetFamily) private var family
    private let gold = Color(red: 0.96, green: 0.84, blue: 0.59)

    private var upcoming: [PrayerScheduleSlot] {
        Array((entry.snapshot?.schedule ?? []).filter { $0.time > entry.date }.prefix(3))
    }

    var body: some View {
        ZStack(alignment: .topTrailing) {
            Circle().stroke(gold.opacity(0.15), lineWidth: 1)
                .frame(width: 112, height: 112).offset(x: 35, y: -42)
            Circle().stroke(gold.opacity(0.11), lineWidth: 1)
                .frame(width: 150, height: 150).offset(x: 35, y: -42)
            if family == .systemMedium, let next = entry.next, let labels = entry.snapshot?.labels {
                HStack(alignment: .center, spacing: 12) {
                    mainContent(next: next, labels: labels)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Rectangle().fill(.white.opacity(0.20)).frame(width: 1).padding(.vertical, 4)
                    VStack(alignment: .leading, spacing: 8) {
                        ForEach(Array(upcoming.dropFirst()), id: \.key) { slot in
                            HStack(spacing: 6) {
                                Text(slot.name).lineLimit(1)
                                Spacer(minLength: 0)
                                Text(slot.timeFormatted).monospacedDigit().foregroundStyle(gold)
                            }.font(.caption2.weight(.medium))
                        }
                    }.frame(maxWidth: .infinity)
                }
            } else if let next = entry.next, let labels = entry.snapshot?.labels {
                mainContent(next: next, labels: labels)
                    .frame(maxWidth: .infinity, alignment: .leading)
            } else {
                VStack(alignment: .leading, spacing: 6) {
                    Image(systemName: "moon.stars").foregroundStyle(gold)
                    Text("Sāat").font(.headline)
                    Image(systemName: "arrow.up.forward.app").font(.caption)
                }.frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .foregroundStyle(.white)
        .containerBackground(for: .widget) {
            LinearGradient(colors: [Color(red: 0.07, green: 0.39, blue: 0.27),
                Color(red: 0.03, green: 0.23, blue: 0.16)], startPoint: .topLeading, endPoint: .bottomTrailing)
        }
        .widgetURL(URL(string: "saat://today/prayer"))
    }

    private func mainContent(next: PrayerScheduleSlot, labels: PrayerActivityLabels) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Label(labels.nextTitle, systemImage: "moon.stars")
                .font(.caption2.weight(.semibold)).foregroundStyle(gold).lineLimit(1)
            Text(next.name).font(.title2.bold()).minimumScaleFactor(0.7).lineLimit(1)
            Text(next.timeFormatted).font(.subheadline.weight(.semibold)).monospacedDigit()
            Text(timerInterval: entry.date...next.time, countsDown: true)
                .font(.caption.monospacedDigit()).foregroundStyle(gold).lineLimit(1)
        }
    }
}

struct PrayerHomeWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: PrayerWidgetSnapshot.kind, provider: PrayerHomeProvider()) { entry in
            PrayerHomeWidgetView(entry: entry)
        }
        .configurationDisplayName("Sāat")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
