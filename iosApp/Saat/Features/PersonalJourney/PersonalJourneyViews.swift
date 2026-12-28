import SwiftUI

private enum JourneyPalette {
    static let forest = Color(red: 0.08, green: 0.27, blue: 0.16)
    static let ink = Color(red: 0.08, green: 0.14, blue: 0.20)
    static let paper = Color(red: 1, green: 0.97, blue: 0.92)
    static let green = Color(red: 0.88, green: 0.93, blue: 0.84)
    static func colors(_ kind: JourneyKind) -> [Color] {
        switch kind {
        case .period: return [Color(red: 0.99, green: 0.93, blue: 0.89), Color(red: 0.97, green: 0.82, blue: 0.78)]
        case .pregnancy: return [Color(red: 0.97, green: 0.94, blue: 0.87), Color(red: 0.88, green: 0.90, blue: 0.75)]
        case .postpartum: return [Color(red: 0.97, green: 0.91, blue: 0.93), Color(red: 0.92, green: 0.82, blue: 0.88)]
        }
    }
}

struct JourneyBannerContent: View {
    let record: JourneyRecord
    var compactGuide = false
    var body: some View {
            ZStack(alignment: .leading) {
                LinearGradient(colors: JourneyPalette.colors(record.kind), startPoint: .leading, endPoint: .trailing)
                HStack(spacing: 0) {
                    VStack(alignment: .leading, spacing: 4) {
                        if !compactGuide {
                            Text(JourneyWords.text("todayJourney") + ":").font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(JourneyPalette.forest)
                        }
                        Text(JourneyWords.text(record.kind.label)).font(.system(size: 22, weight: .bold))
                        Text(compactGuide ? JourneyWords.text("guideSubtitle") : record.subtitle).font(.system(size: 14))
                    }
                    .foregroundStyle(JourneyPalette.ink)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    Image(record.kind.image).resizable().scaledToFit().frame(width: 126, height: 138)
                    Image(systemName: "chevron.right").font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(JourneyPalette.ink).padding(.trailing, 12)
                }
                .padding(.leading, 18)
            }
            .frame(height: 144)
            .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
    }
}

struct JourneyBannerView: View {
    let record: JourneyRecord
    let onTap: () -> Void
    var body: some View {
        Button(action: onTap) { JourneyBannerContent(record: record) }.buttonStyle(.plain)
    }
}

struct JourneyPausedView: View {
    let onTap: () -> Void
    var body: some View {
        Button(action: onTap) {
            VStack(alignment: .leading, spacing: 6) {
                Text(JourneyWords.text("paused")).font(.headline)
                Text(JourneyWords.text("pausedInfo")).font(.subheadline)
            }
            .foregroundStyle(JourneyPalette.forest)
            .frame(maxWidth: .infinity, alignment: .leading).padding(18)
            .background(JourneyPalette.paper, in: RoundedRectangle(cornerRadius: 22))
        }.buttonStyle(.plain)
    }
}

private extension JourneyGender {
    var symbol: String {
        switch self {
        case .male: return "♂"
        case .female: return "♀"
        case .unspecified: return "⊖"
        }
    }
}

private struct JourneyChoiceRow: View {
    let title: String
    let selected: Bool
    var symbol: String? = nil
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                if let symbol { Text(symbol).font(.system(size: 23, weight: .semibold)).foregroundStyle(JourneyPalette.forest) }
                Text(title).font(.system(size: 17, weight: .semibold))
                Spacer()
                Image(systemName: selected ? "largecircle.fill.circle" : "circle")
                    .font(.system(size: 22)).foregroundStyle(selected ? JourneyPalette.forest : .secondary)
            }
            .foregroundStyle(JourneyPalette.ink)
            .padding(16)
            .background(selected ? JourneyPalette.green : JourneyPalette.paper, in: RoundedRectangle(cornerRadius: 16))
            .overlay { RoundedRectangle(cornerRadius: 16).stroke(selected ? JourneyPalette.forest.opacity(0.4) : .brown.opacity(0.15)) }
        }.buttonStyle(.plain)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}

struct JourneyGenderChoices: View {
    @ObservedObject private var store = PersonalJourneyStore.shared
    var body: some View {
        ForEach([JourneyGender.male, .female, .unspecified], id: \.self) { gender in
            JourneyChoiceRow(title: JourneyWords.text(gender == .unspecified ? "noAnswer" : gender.rawValue),
                selected: store.state.gender == gender, symbol: gender.symbol) {
                store.setGender(gender)
            }
        }
    }
}

private struct JourneyArtwork: View {
    let name: String
    var body: some View {
        Image(name).resizable().scaledToFit().frame(maxWidth: .infinity).frame(height: 140)
            .accessibilityHidden(true)
    }
}

struct JourneyOnboardingView: View {
    let onBack: () -> Void
    let onContinue: () -> Void
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var step = 0
    @State private var selected: JourneyKind?

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button {
                    if step > 0 { step -= 1 } else { onBack() }
                } label: { Image(systemName: "arrow.left").font(.title3) }
                Spacer()
                HStack(spacing: 8) {
                    ForEach(0..<3) { i in
                        Capsule().fill(i <= step ? JourneyPalette.forest : .brown.opacity(0.25))
                            .frame(width: 35, height: 5)
                    }
                }
                Spacer()
                Color.clear.frame(width: 22, height: 1)
            }.foregroundStyle(JourneyPalette.forest).padding(.horizontal, 24).padding(.top, 12)
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    JourneyArtwork(name: "JourneyCalendar")
                    Text(JourneyWords.text(step == 0 ? "gender" : step == 1 ? "personal" : selected?.label ?? "personal"))
                        .font(.system(size: 28, weight: .bold)).foregroundStyle(JourneyPalette.ink)
                    Text(JourneyWords.text(step == 0 ? "genderIntro" : step == 1 ? "journeyIntro" : "dateIntro")).font(.subheadline).foregroundStyle(.secondary)
                    if step == 0 {
                        JourneyGenderChoices()
                    } else if step == 1 {
                        JourneyChoiceRow(title: JourneyWords.text("normal"), selected: store.state.active == nil) {
                            selected = nil
                            if let active = store.state.active { store.finish(active.id) }
                        }
                        ForEach(JourneyKind.allCases) { kind in
                            JourneyChoiceRow(title: JourneyWords.text(kind.label), selected: selected == kind) { selected = kind }
                        }
                    } else if let kind = selected {
                        JourneyInlineEditor(kind: kind, existing: nil) { success in
                            if success { onContinue() }
                        }
                    }
                }.padding(24)
            }
            if step < 2 {
                VStack(spacing: 12) {
                    Button {
                        if step == 0 && store.state.gender == .female { step = 1 }
                        else if step == 1, selected != nil { step = 2 }
                        else { onContinue() }
                    } label: {
                        Text(JourneyWords.text("next")).font(.headline).frame(maxWidth: .infinity).padding(16)
                            .background(JourneyPalette.forest, in: Capsule()).foregroundStyle(.white)
                    }
                    Button(JourneyWords.text("skip"), action: onContinue).font(.subheadline.weight(.semibold))
                        .foregroundStyle(JourneyPalette.forest)
                }.padding(.horizontal, 24).padding(.bottom, 20)
            }
        }
        .background(JourneyPalette.paper.ignoresSafeArea())
    }
}

private struct JourneyInlineEditor: View {
    let kind: JourneyKind
    let existing: JourneyRecord?
    let onSaved: (Bool) -> Void
    @State private var start: Date
    @State private var end: Date
    @State private var due: Date
    @State private var hasDue: Bool
    @State private var closed: Bool
    @State private var useLMP = false
    @State private var lmp: Date
    @State private var error = false
    @State private var note: String

    init(kind: JourneyKind, existing: JourneyRecord?, onSaved: @escaping (Bool) -> Void) {
        self.kind = kind
        self.existing = existing
        self.onSaved = onSaved
        let initial = existing.flatMap { JourneyDates.date($0.start) } ?? Date()
        _start = State(initialValue: initial)
        _end = State(initialValue: existing?.end.flatMap(JourneyDates.date) ?? Date())
        _due = State(initialValue: existing?.due.flatMap(JourneyDates.date) ?? Calendar.current.date(byAdding: .day, value: 280, to: initial) ?? Date())
        _hasDue = State(initialValue: existing?.due != nil)
        _closed = State(initialValue: existing?.end != nil)
        _note = State(initialValue: existing?.note ?? "")
        _lmp = State(initialValue: Calendar.current.date(byAdding: .day, value: -280,
            to: existing?.due.flatMap(JourneyDates.date) ?? Calendar.current.date(byAdding: .day, value: 280, to: initial) ?? initial) ?? initial)
    }
    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            DatePicker(JourneyWords.text("start"), selection: $start, in: ...Date(), displayedComponents: .date)
            if kind != .pregnancy {
                Toggle(JourneyWords.text("markEnded"), isOn: $closed)
                if closed {
                    DatePicker(JourneyWords.text("end"), selection: $end, in: ...Date(), displayedComponents: .date)
                }
            }
            if kind == .pregnancy {
                Toggle(JourneyWords.text("due") + " · " + JourneyWords.text("optional"), isOn: $hasDue)
                if hasDue {
                    JourneyChoiceRow(title: JourneyWords.text("dueOption"), selected: !useLMP) {
                        if useLMP { due = Calendar.current.date(byAdding: .day, value: 280, to: lmp) ?? due }
                        useLMP = false
                    }
                    JourneyChoiceRow(title: JourneyWords.text("lmp"), selected: useLMP) {
                        lmp = Calendar.current.date(byAdding: .day, value: -280, to: due) ?? lmp
                        useLMP = true
                    }
                    if useLMP {
                        DatePicker(JourneyWords.text("lmp"), selection: $lmp, in: ...Date(), displayedComponents: .date)
                    } else {
                        DatePicker(JourneyWords.text("dueOption"), selection: $due, displayedComponents: .date)
                    }
                }
            }
            TextField(JourneyWords.text("notesHint"), text: $note, axis: .vertical)
                .lineLimit(3...8).textFieldStyle(.roundedBorder)
            if error { Text(JourneyWords.text("invalid")).font(.footnote).foregroundStyle(.red) }
            Button(JourneyWords.text("save")) {
                var record = existing ?? JourneyRecord(kind: kind, start: JourneyDates.key(start))
                record.start = JourneyDates.key(start)
                record.end = closed ? JourneyDates.key(end) : nil
                let estimated = useLMP ? (Calendar.current.date(byAdding: .day, value: 280, to: lmp) ?? due) : due
                record.due = kind == .pregnancy && hasDue ? JourneyDates.key(estimated) : nil
                record.note = String(note.prefix(2000))
                let ok = PersonalJourneyStore.shared.put(record)
                error = !ok
                onSaved(ok)
            }.buttonStyle(.borderedProminent).tint(JourneyPalette.forest)
        }.foregroundStyle(JourneyPalette.forest)
    }
}

private struct JourneyEditorRoute: Identifiable {
    let id = UUID()
    let kind: JourneyKind
    let record: JourneyRecord?
}

struct PersonalJourneyView: View {
    var initialPage: String = "manage"
    @ObservedObject private var store = PersonalJourneyStore.shared
    @Environment(\.dismiss) private var dismiss
    @State private var editor: JourneyEditorRoute?
    @State private var deleteID: UUID?
    @State private var deletingAll = false
    @State private var birthDate = Date()
    @State private var birthError = false

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if initialPage == "gender" {
                        JourneyGenderChoices()
                    } else {
                        Text(JourneyWords.text("privacy")).font(.subheadline).foregroundStyle(.secondary)
                        if store.state.gender == .female {
                            if let active = store.state.active {
                                NavigationLink(destination: JourneyGuideView(kind: active.kind)) {
                                    JourneyBannerContent(record: active)
                                }.buttonStyle(.plain)
                                NavigationLink(JourneyWords.text("calendar")) { JourneyCalendarView() }
                                NavigationLink(JourneyWords.text("guide")) { JourneyGuideView(kind: active.kind) }
                                Button(JourneyWords.text("edit")) { editor = JourneyEditorRoute(kind: active.kind, record: active) }
                                if active.kind == .pregnancy {
                                    DatePicker(JourneyWords.text("birthDate"), selection: $birthDate, in: ...Date(), displayedComponents: .date)
                                    Button(JourneyWords.text("confirmBirth")) {
                                        birthError = !store.recordBirth(active.id, day: JourneyDates.key(birthDate))
                                    }
                                    if birthError { Text(JourneyWords.text("invalid")).foregroundStyle(.red) }
                                }
                                Button(JourneyWords.text("finish")) { store.finish(active.id) }
                            } else {
                                Text(JourneyWords.text("add")).font(.headline)
                                ForEach(JourneyKind.allCases) { kind in
                                    Button(JourneyWords.text(kind.label)) { editor = JourneyEditorRoute(kind: kind, record: nil) }
                                }
                            }
                            NavigationLink(JourneyWords.text("calendar")) { JourneyCalendarView() }
                            Toggle(JourneyWords.text("pauseTracker"), isOn: Binding(
                                get: { store.state.pauseTracker },
                                set: { store.setPreferences(tracker: $0, reminders: store.state.pauseReminders) }))
                            Toggle(JourneyWords.text("pauseReminders"), isOn: Binding(
                                get: { store.state.pauseReminders },
                                set: { store.setPreferences(tracker: store.state.pauseTracker, reminders: $0) }))
                            Text(JourneyWords.text("pauseInfo")).font(.footnote).foregroundStyle(.secondary)
                        }
                        Text(JourneyWords.text("history")).font(.headline)
                        if store.state.records.isEmpty { Text(JourneyWords.text("empty")).foregroundStyle(.secondary) }
                        ForEach(store.state.records.sorted { $0.start > $1.start }) { record in
                            HStack {
                                VStack(alignment: .leading) {
                                    Text(JourneyWords.text(record.kind.label)).fontWeight(.semibold)
                                    Text(record.start + (record.end.map { " – " + $0 } ?? "")).font(.caption)
                                }
                                Spacer()
                                if store.state.gender == .female {
                                    Button(JourneyWords.text("edit")) { editor = JourneyEditorRoute(kind: record.kind, record: record) }
                                }
                                Button(role: .destructive) { deleteID = record.id } label: { Image(systemName: "trash") }
                            }
                        }
                        if !store.state.records.isEmpty {
                            Button(JourneyWords.text("deleteAll"), role: .destructive) { deletingAll = true }
                        }
                    }
                }.padding(20).frame(maxWidth: 600).frame(maxWidth: .infinity)
            }
            .background(JourneyPalette.paper.ignoresSafeArea())
            .tint(JourneyPalette.forest)
            .navigationTitle(JourneyWords.text(initialPage == "gender" ? "gender" : "personal"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button(JourneyWords.text("back")) { dismiss() } } }
            .sheet(item: $editor) { route in
                NavigationStack {
                    ScrollView {
                        JourneyInlineEditor(kind: route.kind, existing: route.record) { ok in if ok { editor = nil } }.padding(24)
                    }
                    .navigationTitle(JourneyWords.text(route.kind.label))
                    .toolbar { ToolbarItem(placement: .cancellationAction) { Button(JourneyWords.text("cancel")) { editor = nil } } }
                }
            }
            .alert(JourneyWords.text("delete"), isPresented: Binding(
                get: { deleteID != nil || deletingAll },
                set: { if !$0 { deleteID = nil; deletingAll = false } })) {
                    Button(JourneyWords.text("delete"), role: .destructive) {
                        if let id = deleteID { store.remove(id) }
                        else if deletingAll { store.clear() }
                        deleteID = nil
                        deletingAll = false
                    }
                    Button(JourneyWords.text("cancel"), role: .cancel) { deleteID = nil; deletingAll = false }
                } message: { Text(JourneyWords.text("deleteConfirm")) }
        }
    }
}

struct JourneyGuideView: View {
    let kind: JourneyKind
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var showingManage = false
    @State private var editing: JourneyEditorRoute?
    private var record: JourneyRecord? { store.state.active }
    private var source: URL {
        switch kind {
        case .period: return URL(string: "https://quran.com/2/222")!
        case .pregnancy: return URL(string: "https://quran.com/2/184-185")!
        case .postpartum: return URL(string: "https://sunnah.com/tirmidhi:139")!
        }
    }
    private var sourceLabel: String {
        switch kind {
        case .period: return "periodSource"
        case .pregnancy: return "pregnancySource"
        case .postpartum: return "postpartumSource"
        }
    }
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                ZStack(alignment: .leading) {
                    LinearGradient(colors: JourneyPalette.colors(kind), startPoint: .leading, endPoint: .trailing)
                    HStack {
                        VStack(alignment: .leading, spacing: 6) {
                            Text(record?.subtitle ?? JourneyWords.text(kind.label))
                                .font(.system(size: 28, weight: .bold)).foregroundStyle(JourneyPalette.forest)
                            if let date = kind == .pregnancy ? record?.due : record?.start {
                                Text(JourneyWords.text(kind == .pregnancy ? "due" : "start")).font(.subheadline)
                                Text(JourneyDates.date(date)?.formatted(date: .long, time: .omitted) ?? date)
                                    .font(.subheadline.weight(.semibold))
                            }
                        }.frame(maxWidth: .infinity, alignment: .leading)
                        Image(kind.image).resizable().scaledToFit().frame(width: 150, height: 180)
                    }.padding(.leading, 18)
                }.frame(height: 205).clipShape(RoundedRectangle(cornerRadius: 24))
                Button {
                    if kind == .pregnancy, let record {
                        editing = JourneyEditorRoute(kind: kind, record: record)
                    } else { showingManage = true }
                } label: {
                    Text(JourneyWords.text(kind == .pregnancy ? "changeDate" : "manage"))
                        .font(.headline).frame(maxWidth: .infinity).padding(14)
                        .background(JourneyPalette.forest, in: Capsule()).foregroundStyle(.white)
                }
                Text(JourneyWords.text("worshipGuide")).font(.title3.bold()).foregroundStyle(JourneyPalette.forest)
                NavigationLink { JourneyTopicView(kind: kind) } label: {
                    guideRow(kind == .pregnancy ? "pregnancyWorship" : "purification", icon: "saat_salat_active")
                }
                if kind != .pregnancy {
                    NavigationLink { FidyahCalculatorView() } label: {
                        guideRow("fastingQada", icon: "saat_fasting_active")
                    }
                }
                NavigationLink { DoaZikirView() } label: {
                    guideRow("duaDhikr", icon: "saat_doa_active")
                }
                NavigationLink { JourneyCalendarView() } label: {
                    guideRow("calendar", icon: "saat_calendar_active")
                }
                if kind == .postpartum {
                    Link(destination: URL(string: "https://www.who.int/health-topics/maternal-health")!) {
                        guideRow("recovery", icon: "saat_zakat_active")
                    }
                }
                Text(JourneyWords.text("guideIntro")).font(.footnote).foregroundStyle(.secondary)
                Text(JourneyWords.text(sourceLabel)).font(.headline)
                Link(JourneyWords.text("reference"), destination: source)
                if let note = record?.note, !note.isEmpty {
                    Text(JourneyWords.text("journeyNotes")).font(.headline)
                    Text(note)
                }
            }.padding(20).frame(maxWidth: 640).frame(maxWidth: .infinity)
        }
        .background(JourneyPalette.paper.ignoresSafeArea())
        .navigationTitle(JourneyWords.text(kind.label))
        .tint(JourneyPalette.forest)
        .sheet(isPresented: $showingManage) { PersonalJourneyView() }
        .sheet(item: $editing) { route in
            NavigationStack {
                ScrollView {
                    JourneyInlineEditor(kind: route.kind, existing: route.record) { if $0 { editing = nil } }
                        .padding(24)
                }
                .navigationTitle(JourneyWords.text("changeDate"))
                .toolbar { ToolbarItem(placement: .cancellationAction) { Button(JourneyWords.text("cancel")) { editing = nil } } }
            }
        }
    }
    private func guideRow(_ key: String, icon: String) -> some View {
        HStack(spacing: 12) {
            Image(icon).resizable().scaledToFit().frame(width: 28, height: 28)
            Text(JourneyWords.text(key)).fontWeight(.semibold)
            Spacer()
            Image(systemName: "chevron.right").font(.caption.bold())
        }
        .foregroundStyle(JourneyPalette.forest).padding(14)
        .background(.white, in: RoundedRectangle(cornerRadius: 16))
    }
}

private struct JourneyTopicView: View {
    let kind: JourneyKind
    private var info: String {
        switch kind {
        case .period: return "periodInfo"
        case .pregnancy: return "pregnancyInfo"
        case .postpartum: return "postpartumInfo"
        }
    }
    private var source: URL {
        switch kind {
        case .period: return URL(string: "https://quran.com/2/222")!
        case .pregnancy: return URL(string: "https://quran.com/2/184-185")!
        case .postpartum: return URL(string: "https://sunnah.com/tirmidhi:139")!
        }
    }
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                JourneyArtwork(name: kind.image)
                Text(JourneyWords.text(kind.label)).font(.title.bold())
                Text(JourneyWords.text(info)).font(.body)
                Link(JourneyWords.text("reference"), destination: source)
            }.padding(24)
        }
        .background(JourneyPalette.paper.ignoresSafeArea())
        .navigationTitle(JourneyWords.text("worshipGuide"))
        .tint(JourneyPalette.forest)
    }
}

struct JourneyCalendarView: View {
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var month = Date()
    @State private var selected = Date()
    private let cal = Calendar(identifier: .gregorian)
    private let columns = Array(repeating: GridItem(.flexible(), spacing: 3), count: 7)
    private var first: Date { cal.date(from: cal.dateComponents([.year, .month], from: month)) ?? month }
    private var offset: Int { (cal.component(.weekday, from: first) + 5) % 7 }
    private var count: Int { cal.range(of: .day, in: .month, for: first)?.count ?? 30 }
    private func predicted(_ date: Date) -> Bool {
        guard store.state.active == nil else { return false }
        let starts = store.state.records.filter { $0.kind == .period }.map(\.start).sorted()
        guard let last = starts.last, starts.count >= 2 else { return false }
        let intervals = zip(starts, starts.dropFirst()).map { JourneyDates.days($0.0, $0.1) }.filter { (15...60).contains($0) }.suffix(6)
        let key = JourneyDates.key(date)
        guard !intervals.isEmpty, key > last, key > store.today else { return false }
        let interval = intervals.reduce(0, +) / intervals.count
        let lengths = store.state.records.filter { $0.kind == .period && $0.end != nil }
            .map { JourneyDates.days($0.start, $0.end!) + 1 }.suffix(3)
        let duration = lengths.isEmpty ? 1 : lengths.reduce(0, +) / lengths.count
        return JourneyDates.days(last, key) % interval < duration
    }
    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                HStack {
                    Button { month = cal.date(byAdding: .month, value: -1, to: month) ?? month } label: { Image(systemName: "chevron.left") }
                    Spacer()
                    Text(month.formatted(.dateTime.month(.wide).year())).font(.headline)
                    Spacer()
                    Button { month = cal.date(byAdding: .month, value: 1, to: month) ?? month } label: { Image(systemName: "chevron.right") }
                }
                LazyVGrid(columns: columns, spacing: 6) {
                    ForEach(Array(["M", "T", "W", "T", "F", "S", "S"].enumerated()), id: \.offset) { _, day in
                        Text(day).font(.caption).foregroundStyle(.secondary)
                    }
                    ForEach(0..<(offset + count), id: \.self) { index in
                        if index < offset { Color.clear.frame(height: 36) }
                        else if let day = cal.date(byAdding: .day, value: index - offset, to: first) {
                            let key = JourneyDates.key(day)
                            let record = store.state.records.first { $0.includes(key) }
                            Button { selected = day } label: {
                                Text("\(index - offset + 1)").frame(maxWidth: .infinity).frame(height: 36)
                                    .background(key == JourneyDates.key(selected) ? JourneyPalette.green :
                                        record.map { JourneyPalette.colors($0.kind)[1] } ?? (predicted(day) ? JourneyPalette.colors(.period)[0] : .clear),
                                        in: RoundedRectangle(cornerRadius: 10))
                            }.buttonStyle(.plain)
                        }
                    }
                }
                Text(selected.formatted(date: .long, time: .omitted)).font(.headline)
                let record = store.state.records.first { $0.includes(JourneyDates.key(selected)) }
                Text(record.map { JourneyWords.text("logged") + " · " + JourneyWords.text($0.kind.label) }
                     ?? JourneyWords.text(predicted(selected) ? "predicted" : "normal"))
                Text(JourneyWords.text("predictionNote")).font(.footnote).foregroundStyle(.secondary)
            }.padding(20)
        }.navigationTitle(JourneyWords.text("calendar")).tint(JourneyPalette.forest)
    }
}

private struct JourneyGenderSheet: View {
    @Environment(\.dismiss) private var dismiss
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var selection = JourneyGender.unspecified

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(JourneyWords.text("gender")).font(.system(size: 26, weight: .bold))
            Text(JourneyWords.text("genderIntro")).font(.subheadline).foregroundStyle(.secondary)
            ForEach([JourneyGender.male, .female, .unspecified], id: \.self) { gender in
                JourneyChoiceRow(title: JourneyWords.text(gender == .unspecified ? "noAnswer" : gender.rawValue),
                    selected: selection == gender, symbol: gender.symbol) {
                    selection = gender
                }
            }
            Button {
                store.setGender(selection)
                dismiss()
            } label: {
                Text(JourneyWords.text("save")).font(.headline).frame(maxWidth: .infinity).padding(14)
                    .foregroundStyle(.white).background(JourneyPalette.forest, in: Capsule())
            }
        }
        .padding(20)
        .background(JourneyPalette.paper.ignoresSafeArea())
        .presentationDetents([.medium, .large])
        .presentationDragIndicator(.visible)
        .onAppear { selection = store.state.gender }
    }
}

struct JourneySheet: View {
    let page: String
    @Environment(\.dismiss) private var dismiss
    @ObservedObject private var store = PersonalJourneyStore.shared
    var body: some View {
        if page == "gender" {
            JourneyGenderSheet()
        } else if page == "guide", let active = store.state.active {
            NavigationStack {
                JourneyGuideView(kind: active.kind)
                    .toolbar {
                        ToolbarItem(placement: .cancellationAction) { Button(JourneyWords.text("back")) { dismiss() } }
                        ToolbarItem(placement: .primaryAction) {
                            NavigationLink(JourneyWords.text("manage")) { PersonalJourneyView() }
                        }
                    }
            }
        } else {
            PersonalJourneyView(initialPage: page)
        }
    }
}
