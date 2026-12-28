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

private struct JourneyLandscape: Shape {
    func path(in rect: CGRect) -> Path {
        let w = rect.width, h = rect.height
        return Path { p in
            p.move(to: CGPoint(x: 0, y: h * 0.78))
            p.addCurve(to: CGPoint(x: w * 0.67, y: h * 0.75),
                control1: CGPoint(x: w * 0.25, y: h * 0.48), control2: CGPoint(x: w * 0.42, y: h * 1.02))
            p.addCurve(to: CGPoint(x: w, y: h * 0.64),
                control1: CGPoint(x: w * 0.82, y: h * 0.59), control2: CGPoint(x: w * 0.92, y: h * 0.75))
            p.addLine(to: CGPoint(x: w, y: h)); p.addLine(to: CGPoint(x: 0, y: h)); p.closeSubpath()
        }
    }
}

struct JourneyBannerContent: View {
    let record: JourneyRecord
    var compactGuide = false
    var body: some View {
            ZStack(alignment: .leading) {
                LinearGradient(colors: JourneyPalette.colors(record.kind), startPoint: .leading, endPoint: .trailing)
                JourneyLandscape().fill(JourneyPalette.forest.opacity(0.09)).accessibilityHidden(true)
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
                    if compactGuide {
                        ZStack(alignment: .bottomLeading) {
                            Image(record.kind.image).resizable().scaledToFit().frame(width: 34, height: 34)
                            Image("JourneyMascot").resizable().scaledToFit()
                                .frame(width: 90, height: 104).frame(width: 100, alignment: .trailing)
                        }.accessibilityHidden(true)
                    } else {
                        Image(record.kind.image).resizable().scaledToFit().frame(width: 126, height: 138)
                    }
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
    var icon: String? = nil
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                if let icon {
                    Image(icon).resizable().scaledToFit().frame(width: 26, height: 26)
                } else if let symbol {
                    Text(symbol).font(.system(size: 23, weight: .semibold)).foregroundStyle(JourneyPalette.forest)
                }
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

private struct JourneyScreen<Content: View>: View {
    @Environment(\.dismiss) private var dismiss
    let title: String
    var onBack: (() -> Void)? = nil
    @ViewBuilder var content: Content

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                HStack(spacing: 10) {
                    Button { if let onBack { onBack() } else { dismiss() } } label: {
                        Image(systemName: "arrow.left").font(.system(size: 19, weight: .semibold))
                            .frame(width: 44, height: 44)
                    }
                    Text(title).font(.system(size: 23, weight: .bold)).foregroundStyle(JourneyPalette.ink)
                    Spacer(minLength: 0)
                    Image("JourneyLeaves").resizable().scaledToFit().frame(width: 48, height: 48)
                        .accessibilityHidden(true)
                }
                content
                HStack {
                    Image("JourneyLeaves").resizable().scaledToFit().frame(width: 60, height: 42)
                    Spacer()
                }.accessibilityHidden(true)
            }.padding(.horizontal, 20).padding(.top, 8).padding(.bottom, 18)
            .frame(maxWidth: 640).frame(maxWidth: .infinity)
        }
        .foregroundStyle(JourneyPalette.forest)
        .background(JourneyPalette.paper.ignoresSafeArea())
        .navigationBarHidden(true)
    }
}

private struct JourneyPrimary: View {
    let title: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Text(title).font(.system(size: 16, weight: .bold))
                .frame(maxWidth: .infinity).frame(minHeight: 52)
                .foregroundStyle(.white).background(Color(red: 0, green: 0.40, blue: 0.24), in: Capsule())
        }.buttonStyle(.plain)
    }
}

private struct JourneyRow: View {
    let title: String
    let icon: String
    let action: () -> Void
    var body: some View {
        Button(action: action) { JourneyRowLabel(title: title, icon: icon) }.buttonStyle(.plain)
    }
}

private struct JourneyRowLabel: View {
    let title: String
    let icon: String
    var body: some View {
        HStack(spacing: 12) {
            Image(icon).resizable().scaledToFit().frame(width: 28, height: 28)
            Text(title).font(.system(size: 16, weight: .semibold)).foregroundStyle(JourneyPalette.ink)
            Spacer()
            Image(systemName: "chevron.right").font(.system(size: 13, weight: .semibold))
        }
        .foregroundStyle(JourneyPalette.forest).padding(13)
        .background(JourneyPalette.paper, in: RoundedRectangle(cornerRadius: 15))
        .overlay { RoundedRectangle(cornerRadius: 15).stroke(Color.brown.opacity(0.18)) }
    }
}

private struct JourneyHero: View {
    let record: JourneyRecord
    var body: some View {
        HStack(spacing: 0) {
            VStack(alignment: .leading, spacing: 7) {
                Text(record.subtitle).font(.system(size: 26, weight: .bold)).foregroundStyle(JourneyPalette.forest)
                if let date = record.kind == .pregnancy ? record.due : record.start {
                    Text(JourneyWords.text(record.kind == .pregnancy ? "due" : "start"))
                        .font(.subheadline)
                    Text(JourneyDates.date(date)?.formatted(date: .abbreviated, time: .omitted) ?? date)
                        .font(.subheadline.weight(.semibold))
                }
                if record.kind == .pregnancy, let due = record.due {
                    let elapsed = max(0, 280 - JourneyDates.days(JourneyDates.key(Date()), due))
                    ProgressView(value: min(1, Double(elapsed) / 280)).tint(JourneyPalette.forest)
                }
            }.frame(maxWidth: .infinity, alignment: .leading).padding(.leading, 16)
            Image(record.kind.image).resizable().scaledToFit().frame(width: 150, height: 174)
        }
        .foregroundStyle(JourneyPalette.ink)
        .frame(maxWidth: .infinity, minHeight: 184)
        .background {
            ZStack {
                LinearGradient(colors: JourneyPalette.colors(record.kind), startPoint: .leading, endPoint: .trailing)
                JourneyLandscape().fill(JourneyPalette.forest.opacity(0.09))
            }
        }
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
    }
}

struct JourneyWorshipTopic: Identifiable {
    let key: String
    let title: String
    let body: String
    let source: String
    var id: String { key }
    var icon: String {
        switch key {
        case "prayerPeriod", "prayerPreg", "prayerPost": return "worship_ui_salat"
        case "fastPeriod", "fastPreg", "fastPost": return "worship_ui_fasting"
        case "quran": return "worship_ui_quran"
        default: return "worship_ui_ibadah"
        }
    }
    static func all(_ kind: JourneyKind) -> [Self] {
        let prayer: Self
        let fasting: Self
        switch kind {
        case .period:
            prayer = .init(key: "prayerPeriod", title: "worshipPeriod", body: "prayerPeriodBody", source: "https://sunnah.com/muslim:335c")
            fasting = .init(key: "fastPeriod", title: "fastingTopic", body: "fastPeriodBody", source: "https://sunnah.com/muslim:335c")
        case .pregnancy:
            prayer = .init(key: "prayerPreg", title: "worshipPregnancy", body: "prayerPregBody", source: "https://sunnah.com/bukhari:1117")
            fasting = .init(key: "fastPreg", title: "pregFasting", body: "fastPregBody", source: "https://sunnah.com/abudawud:2408")
        case .postpartum:
            prayer = .init(key: "prayerPost", title: "worshipPostpartum", body: "prayerPostBody", source: "https://sunnah.com/tirmidhi:139")
            fasting = .init(key: "fastPost", title: "fastingTopic", body: "fastPostBody", source: "https://islam.nu.or.id/amp/bahtsul-masail/bolehkah-menunda-qadha-puasa-ramadhan-sebab-menyusui-hbSyI")
        }
        return [prayer, fasting] + (kind == .pregnancy ? [] : [
            .init(key: "quran", title: "quranTopic", body: "quranBody", source: "https://nu.or.id/amp/bahtsul-masail/bolehkan-wanita-haid-mengajar-al-qur-an-7Llbw")
        ])
    }
}

struct JourneyWorshipSection: View {
    let kind: JourneyKind
    let onTopic: (String) -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(JourneyWords.text("worshipGuide")).font(.title3.bold()).foregroundStyle(JourneyPalette.ink)
            ForEach(JourneyWorshipTopic.all(kind)) { topic in
                JourneyRow(title: JourneyWords.text(topic.title), icon: topic.icon) { onTopic(topic.key) }
            }
            NavigationLink { DoaZikirView() } label: {
                JourneyRowLabel(title: JourneyWords.text("duaDhikr"), icon: "worship_ui_doa")
            }.buttonStyle(.plain)
        }
    }
}

private struct JourneyTopicDetail: View {
    let kind: JourneyKind
    let topic: JourneyWorshipTopic
    var body: some View {
        JourneyScreen(title: JourneyWords.text(topic.title)) {
            Image(kind.image).resizable().scaledToFit().frame(height: 145).frame(maxWidth: .infinity)
            Text(JourneyWords.text(topic.title)).font(.title2.bold()).foregroundStyle(JourneyPalette.ink)
            Text(JourneyWords.text(topic.body)).font(.body).foregroundStyle(JourneyPalette.ink)
                .lineSpacing(4).fixedSize(horizontal: false, vertical: true)
            Text(JourneyWords.text("reference")).font(.headline)
            if let url = URL(string: topic.source) {
                Link(JourneyWords.text("reference") + " · " + (url.host ?? ""), destination: url)
                    .font(.subheadline.weight(.semibold))
            }
        }
    }
}

struct JourneyOnboardingView: View {
    let onBack: () -> Void
    let onContinue: () -> Void
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var step = 0
    @State private var selected: JourneyKind?
    var body: some View {
        JourneyScreen(title: "", onBack: {
            if step > 0 { step -= 1 } else { onBack() }
        }) {
            HStack(spacing: 8) {
                ForEach(0..<3) { i in
                    Capsule().fill(i <= step ? JourneyPalette.forest : Color.brown.opacity(0.25))
                        .frame(width: 34, height: 5)
                }
            }.frame(maxWidth: .infinity)
            Image(step == 0 ? "JourneyMascot" : "JourneyCalendar").resizable().scaledToFit()
                .frame(height: 145).frame(maxWidth: .infinity)
            Text(JourneyWords.text(step == 0 ? "gender" : "personal"))
                .font(.system(size: 28, weight: .bold)).foregroundStyle(JourneyPalette.ink)
            Text(JourneyWords.text(step == 0 ? "genderIntro" : "journeyIntro"))
                .font(.subheadline).foregroundStyle(JourneyPalette.ink)
            if step == 0 { JourneyGenderChoices() }
            else if step == 1 {
                JourneyChoiceRow(title: JourneyWords.text("normal"), selected: selected == nil, symbol: "–") { selected = nil }
                ForEach(JourneyKind.allCases) { kind in
                    JourneyChoiceRow(title: JourneyWords.text(kind.nameKey), selected: selected == kind, icon: kind.journeyIcon) { selected = kind }
                }
            } else if let selected {
                Text(JourneyWords.text(selected.nameKey)).font(.title2.bold())
                JourneyInlineEditor(kind: selected) { ok in if ok { onContinue() } }
            }
            if step < 2 {
                JourneyPrimary(title: JourneyWords.text("next")) {
                    if step == 0 && store.state.gender == .female { step = 1 }
                    else if step == 1 && selected != nil { step = 2 }
                    else { onContinue() }
                }
                Button(JourneyWords.text("skip"), action: onContinue)
                    .font(.subheadline.weight(.semibold)).frame(maxWidth: .infinity)
            }
        }
    }
}

private struct JourneyEditorRoute: Identifiable {
    let id = UUID()
    let kind: JourneyKind
    var record: JourneyRecord? = nil
    var date = Date()
    var finishOn: Date? = nil
}

private struct JourneyInlineEditor: View {
    let kind: JourneyKind
    var existing: JourneyRecord? = nil
    var initialDate = Date()
    var finishOn: Date? = nil
    var requireDue = false
    let onSaved: (Bool) -> Void
    @State private var start: Date
    @State private var end: Date
    @State private var due: Date
    @State private var hasDue: Bool
    @State private var closed: Bool
    @State private var useLMP = false
    @State private var lmp: Date
    @State private var note: String
    @State private var symptoms: Set<String>
    @State private var error = false
    @State private var pending: JourneyRecord?

    init(kind: JourneyKind, existing: JourneyRecord? = nil, initialDate: Date = Date(),
         finishOn: Date? = nil, requireDue: Bool = false, onSaved: @escaping (Bool) -> Void) {
        self.kind = kind; self.existing = existing; self.initialDate = initialDate
        self.finishOn = finishOn; self.requireDue = requireDue; self.onSaved = onSaved
        let start = existing.flatMap { JourneyDates.date($0.start) } ?? initialDate
        let due = existing?.due.flatMap(JourneyDates.date) ?? Calendar.current.date(byAdding: .day, value: 280, to: start) ?? start
        _start = State(initialValue: start)
        _end = State(initialValue: finishOn ?? existing?.end.flatMap(JourneyDates.date) ?? Date())
        _due = State(initialValue: due)
        _hasDue = State(initialValue: existing?.due != nil || requireDue)
        _closed = State(initialValue: finishOn != nil || existing?.end != nil)
        _lmp = State(initialValue: Calendar.current.date(byAdding: .day, value: -280, to: due) ?? start)
        _note = State(initialValue: existing?.note ?? "")
        _symptoms = State(initialValue: Set(existing?.symptoms ?? []))
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            if finishOn != nil {
                DatePicker(JourneyWords.text("end"), selection: $end, in: ...Date(), displayedComponents: .date)
                Text(JourneyWords.text("endInfo")).font(.subheadline).padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(JourneyPalette.green, in: RoundedRectangle(cornerRadius: 14))
            } else if kind == .pregnancy {
                Text(JourneyWords.text("dateIntro")).font(.subheadline)
                if !requireDue { Toggle(JourneyWords.text("due") + " · " + JourneyWords.text("optional"), isOn: $hasDue) }
                if hasDue {
                    JourneyChoiceRow(title: JourneyWords.text("dueOption"), selected: !useLMP) {
                        if useLMP { due = Calendar.current.date(byAdding: .day, value: 280, to: lmp) ?? due }
                        useLMP = false
                    }
                    JourneyChoiceRow(title: JourneyWords.text("lmp"), selected: useLMP) {
                        lmp = Calendar.current.date(byAdding: .day, value: -280, to: due) ?? lmp
                        useLMP = true
                    }
                    if useLMP { DatePicker(JourneyWords.text("lmp"), selection: $lmp, in: ...Date(), displayedComponents: .date) }
                    else { DatePicker(JourneyWords.text("dueOption"), selection: $due, displayedComponents: .date) }
                }
                Text(JourneyWords.text("dateIntro")).font(.footnote)
            } else {
                DatePicker(JourneyWords.text("start"), selection: $start, in: ...Date(), displayedComponents: .date)
                if kind == .period {
                    Text(JourneyWords.text("symptoms")).font(.headline)
                    HStack {
                        ForEach(["cramps", "tired", "headache"], id: \.self) { key in
                            Button { if symptoms.contains(key) { symptoms.remove(key) } else { symptoms.insert(key) } } label: {
                                Text(JourneyWords.text(key)).font(.caption.weight(.semibold)).padding(8)
                                    .background(symptoms.contains(key) ? JourneyPalette.green : JourneyPalette.paper, in: Capsule())
                            }
                        }
                    }
                }
                Toggle(JourneyWords.text("markEnded"), isOn: $closed)
                if closed { DatePicker(JourneyWords.text("end"), selection: $end, in: ...Date(), displayedComponents: .date) }
            }
            if finishOn == nil {
                TextField(JourneyWords.text("notesHint"), text: $note, axis: .vertical)
                    .lineLimit(3...8).textFieldStyle(.roundedBorder)
            }
            if error { Text(JourneyWords.text("invalid")).font(.footnote).foregroundStyle(.red) }
            JourneyPrimary(title: JourneyWords.text(finishOn == nil ? "save" : "confirmEnd")) { save() }
        }
        .tint(JourneyPalette.forest)
        .alert(JourneyWords.text("saveChanges"), isPresented: Binding(
            get: { pending != nil }, set: { if !$0 { pending = nil } })) {
                Button(JourneyWords.text("save")) {
                    if let pending { let ok = PersonalJourneyStore.shared.transition(pending); error = !ok; onSaved(ok) }
                    pending = nil
                }
                Button(JourneyWords.text("cancel"), role: .cancel) { pending = nil }
            } message: { Text(JourneyWords.text("transitionInfo")) }
    }
    private func save() {
        var record = existing ?? JourneyRecord(kind: kind, start: JourneyDates.key(start))
        record.start = JourneyDates.key(start)
        record.end = closed ? JourneyDates.key(end) : nil
        let estimated = useLMP ? (Calendar.current.date(byAdding: .day, value: 280, to: lmp) ?? due) : due
        record.due = kind == .pregnancy && hasDue ? JourneyDates.key(estimated) : nil
        record.note = String(note.prefix(2000))
        record.symptoms = Array(symptoms).sorted()
        let store = PersonalJourneyStore.shared
        if existing == nil, let active = store.state.active, active.kind != kind, record.start > active.start {
            pending = record
        } else {
            let ok = store.put(record); error = !ok; onSaved(ok)
        }
    }
}

private struct JourneyEditorScreen: View {
    let route: JourneyEditorRoute
    @Environment(\.dismiss) private var dismiss
    var body: some View {
        JourneyScreen(title: JourneyWords.text(route.finishOn == nil ? route.kind.nameKey : "logEnd")) {
            JourneyInlineEditor(kind: route.kind, existing: route.record, initialDate: route.date, finishOn: route.finishOn) {
                if $0 { dismiss() }
            }
        }
    }
}

struct PersonalJourneyView: View {
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var selected: JourneyKind?
    @State private var initialized = false
    @State private var editor: JourneyEditorRoute?
    @State private var deleting: UUID?
    @State private var deletingAll = false
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        JourneyScreen(title: JourneyWords.text("personal")) {
            if store.state.gender == .female {
                if let active = store.state.active { JourneyHero(record: active) }
                else {
                    HStack {
                        Text(JourneyWords.text("personal")).font(.title3.bold())
                        Spacer()
                        Image("JourneyMascot").resizable().scaledToFit().frame(width: 120, height: 120)
                    }.padding(16).frame(maxWidth: .infinity)
                        .background(LinearGradient(colors: [JourneyPalette.paper, JourneyPalette.green],
                            startPoint: .leading, endPoint: .trailing), in: RoundedRectangle(cornerRadius: 22))
                }
                Text(JourneyWords.text("currentCondition")).font(.title3.bold())
                JourneyChoiceRow(title: JourneyWords.text("normal"), selected: selected == nil, symbol: "–") { selected = nil }
                ForEach(JourneyKind.allCases) { kind in
                    JourneyChoiceRow(title: JourneyWords.text(kind.nameKey), selected: selected == kind, icon: kind.journeyIcon) { selected = kind }
                }
                JourneyPrimary(title: JourneyWords.text("saveChanges")) {
                    if selected == store.state.active?.kind { dismiss() }
                    else if let selected { editor = .init(kind: selected) }
                    else if let active = store.state.active { editor = .init(kind: active.kind, record: active, finishOn: Date()) }
                }
                if let active = store.state.active {
                    NavigationLink { JourneyGuideView(kind: active.kind) } label: {
                        JourneyRowLabel(title: JourneyWords.text("worshipGuide"), icon: "worship_ui_ibadah")
                    }.buttonStyle(.plain)
                }
                Toggle(JourneyWords.text("pauseTracker"), isOn: Binding(
                    get: { store.state.pauseTracker },
                    set: { store.setPreferences(tracker: $0, reminders: store.state.pauseReminders) }))
                Toggle(JourneyWords.text("pauseReminders"), isOn: Binding(
                    get: { store.state.pauseReminders },
                    set: { store.setPreferences(tracker: store.state.pauseTracker, reminders: $0) }))
            } else { Text(JourneyWords.text("genderIntro")).font(.subheadline) }
            Text(JourneyWords.text("privateData")).font(.title3.bold())
            Text(JourneyWords.text("privacy")).font(.footnote)
            ForEach(store.state.records.sorted { $0.start > $1.start }) { record in
                HStack {
                    VStack(alignment: .leading) {
                        Text(JourneyWords.text(record.kind.nameKey)).fontWeight(.semibold)
                        Text(record.start + (record.end.map { " – " + $0 } ?? "")).font(.caption)
                    }
                    Spacer()
                    if store.state.gender == .female {
                        Button(JourneyWords.text("edit")) { editor = .init(kind: record.kind, record: record) }
                    }
                    Button(role: .destructive) { deleting = record.id } label: { Image(systemName: "trash") }
                }.padding(12).background(JourneyPalette.paper, in: RoundedRectangle(cornerRadius: 14))
            }
            if store.state.records.isEmpty { Text(JourneyWords.text("empty")).font(.subheadline) }
            if !store.state.records.isEmpty {
                Button(JourneyWords.text("deleteAll"), role: .destructive) { deletingAll = true }
            }
        }
        .onAppear { if !initialized { selected = store.state.active?.kind; initialized = true } }
        .fullScreenCover(item: $editor) { JourneyEditorScreen(route: $0) }
        .alert(JourneyWords.text("delete"), isPresented: Binding(
            get: { deleting != nil || deletingAll },
            set: { if !$0 { deleting = nil; deletingAll = false } })) {
                Button(JourneyWords.text("delete"), role: .destructive) {
                    if let deleting { store.remove(deleting) } else if deletingAll { store.clear() }
                    deleting = nil; deletingAll = false
                }
                Button(JourneyWords.text("cancel"), role: .cancel) { deleting = nil; deletingAll = false }
            } message: { Text(JourneyWords.text("deleteConfirm")) }
    }
}

private struct JourneyBirthScreen: View {
    let record: JourneyRecord
    @Environment(\.dismiss) private var dismiss
    @State private var date = Date()
    @State private var error = false
    var body: some View {
        JourneyScreen(title: JourneyWords.text("confirmBirthTitle")) {
            Text(JourneyWords.text("recordBirthInfo")).font(.subheadline)
            DatePicker(JourneyWords.text("birthDate"), selection: $date, in: ...Date(), displayedComponents: .date)
            if error { Text(JourneyWords.text("invalid")).foregroundStyle(.red) }
            JourneyPrimary(title: JourneyWords.text("confirmBirth")) {
                if PersonalJourneyStore.shared.recordBirth(record.id, day: JourneyDates.key(date)) { dismiss() }
                else { error = true }
            }
        }
    }
}

struct JourneyGuideView: View {
    let kind: JourneyKind
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var editor: JourneyEditorRoute?
    @State private var birth = false
    private var record: JourneyRecord? { store.state.active?.kind == kind ? store.state.active : nil }
    var body: some View {
        JourneyScreen(title: JourneyWords.text(kind.label)) {
            if let record {
                JourneyHero(record: record)
                if kind == .period {
                    NavigationLink { JourneyCalendarView() } label: { JourneyPrimaryLabel(title: JourneyWords.text("openCalendar")) }
                } else if kind == .pregnancy {
                    JourneyPrimary(title: JourneyWords.text("changeDue")) { editor = .init(kind: kind, record: record) }
                    JourneyRow(title: JourneyWords.text("birth"), icon: "saat_calendar_active") { birth = true }
                } else {
                    JourneyPrimary(title: JourneyWords.text("endPostpartum")) {
                        editor = .init(kind: kind, record: record, finishOn: Date())
                    }
                }
                Text(JourneyWords.text("worshipGuide")).font(.title3.bold())
                ForEach(JourneyWorshipTopic.all(kind)) { topic in
                    NavigationLink { JourneyTopicDetail(kind: kind, topic: topic) } label: {
                        JourneyRowLabel(title: JourneyWords.text(topic.title), icon: topic.icon)
                    }.buttonStyle(.plain)
                }
                NavigationLink { DoaZikirView() } label: {
                    JourneyRowLabel(title: JourneyWords.text("duaDhikr"), icon: "worship_ui_doa")
                }.buttonStyle(.plain)
                if kind == .postpartum, let url = URL(string: "https://www.who.int/health-topics/maternal-health") {
                    Link(JourneyWords.text("recovery"), destination: url)
                }
                Text(JourneyWords.text("journeyNotes")).font(.title3.bold())
                JourneyRow(title: JourneyWords.text("notes"), icon: "saat_edit_active") {
                    editor = .init(kind: kind, record: record)
                }
                if let note = record.note, !note.isEmpty { Text(note).font(.subheadline) }
            }
        }
        .fullScreenCover(item: $editor) { JourneyEditorScreen(route: $0) }
        .fullScreenCover(isPresented: $birth) {
            if let record { JourneyBirthScreen(record: record) }
        }
    }
}

private struct JourneyPrimaryLabel: View {
    let title: String
    var body: some View {
        Text(title).font(.headline).frame(maxWidth: .infinity).frame(minHeight: 52)
            .foregroundStyle(.white).background(Color(red: 0, green: 0.40, blue: 0.24), in: Capsule())
    }
}

struct JourneyCalendarView: View {
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var month = Date()
    @State private var selected = Date()
    @State private var editor: JourneyEditorRoute?
    private let cal = Calendar(identifier: .gregorian)
    private let columns = Array(repeating: GridItem(.flexible(), spacing: 3), count: 7)
    private var first: Date { cal.date(from: cal.dateComponents([.year, .month], from: month)) ?? month }
    private var offset: Int { (cal.component(.weekday, from: first) + 5) % 7 }
    private var count: Int { cal.range(of: .day, in: .month, for: first)?.count ?? 30 }
    private var periods: [JourneyRecord] { store.state.records.filter { $0.kind == .period }.sorted { $0.start < $1.start } }
    private var interval: Int? {
        let values = zip(periods, periods.dropFirst()).map { JourneyDates.days($0.0.start, $0.1.start) }
            .filter { (15...60).contains($0) }.suffix(6)
        return values.isEmpty ? nil : values.reduce(0, +) / values.count
    }
    private func predicted(_ date: Date) -> Bool {
        guard store.state.active == nil, let last = periods.last?.start, let interval,
              JourneyDates.key(date) > store.today, JourneyDates.key(date) > last else { return false }
        let lengths = periods.compactMap { r in r.end.map { JourneyDates.days(r.start, $0) + 1 } }.suffix(3)
        let duration = lengths.isEmpty ? 1 : lengths.reduce(0, +) / lengths.count
        return JourneyDates.days(last, JourneyDates.key(date)) % interval < duration
    }
    var body: some View {
        let selectedRecord = periods.first { $0.includes(JourneyDates.key(selected)) }
        let active = store.state.active?.kind == .period ? store.state.active : nil
        JourneyScreen(title: JourneyWords.text("periodCalendar")) {
            HStack {
                Button { month = cal.date(byAdding: .month, value: -1, to: month) ?? month } label: {
                    Image(systemName: "chevron.left").frame(width: 44, height: 40)
                }
                Spacer()
                Text(month.formatted(.dateTime.month(.wide).year())).font(.headline)
                Spacer()
                Button { month = cal.date(byAdding: .month, value: 1, to: month) ?? month } label: {
                    Image(systemName: "chevron.right").frame(width: 44, height: 40)
                }
            }.background(JourneyPalette.green, in: Capsule())
            LazyVGrid(columns: columns, spacing: 5) {
                let days = cal.veryShortStandaloneWeekdaySymbols
                ForEach(Array((Array(days.dropFirst()) + [days[0]]).enumerated()), id: \.offset) { _, day in
                    Text(day).font(.caption.weight(.semibold)).frame(maxWidth: .infinity)
                }
                ForEach(0..<(offset + count), id: \.self) { index in
                    if index < offset { Color.clear.frame(height: 36) }
                    else if let day = cal.date(byAdding: .day, value: index - offset, to: first) {
                        let key = JourneyDates.key(day)
                        let logged = periods.contains { $0.includes(key) }
                        Button { selected = day } label: {
                            Text("\(index - offset + 1)").font(.system(size: 14, weight: .medium))
                                .frame(maxWidth: .infinity).frame(height: 36)
                                .background(logged ? Color(red: 0.96, green: 0.66, blue: 0.66) : .clear,
                                    in: RoundedRectangle(cornerRadius: 10))
                                .overlay {
                                    if key == JourneyDates.key(selected) {
                                        RoundedRectangle(cornerRadius: 10).stroke(JourneyPalette.forest, lineWidth: 2)
                                    } else if predicted(day) {
                                        RoundedRectangle(cornerRadius: 10).stroke(Color.pink, style: StrokeStyle(lineWidth: 1, dash: [3, 2]))
                                    }
                                }
                        }.buttonStyle(.plain)
                    }
                }
            }.padding(10).background(JourneyPalette.paper, in: RoundedRectangle(cornerRadius: 18))
                .overlay { RoundedRectangle(cornerRadius: 18).stroke(Color.brown.opacity(0.18)) }
            HStack(spacing: 18) {
                Label(JourneyWords.text("logged"), systemImage: "circle.fill").foregroundStyle(.pink)
                Label(JourneyWords.text("estimated"), systemImage: "circle")
            }.font(.caption)
            if let selectedRecord {
                HStack {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(JourneyWords.text("day") + " " + String(JourneyDates.days(selectedRecord.start, JourneyDates.key(selected)) + 1))
                            .font(.title2.bold())
                        Text(selectedRecord.start).font(.subheadline)
                    }
                    Spacer()
                    Image("JourneyPeriod").resizable().scaledToFit().frame(width: 100, height: 100)
                }.padding(12).background(JourneyPalette.colors(.period)[0], in: RoundedRectangle(cornerRadius: 20))
            } else { Text(selected.formatted(date: .long, time: .omitted)).font(.headline) }
            if let active {
                JourneyPrimary(title: JourneyWords.text("logEnd")) {
                    editor = .init(kind: .period, record: active, finishOn: Date())
                }
            } else if let selectedRecord {
                JourneyPrimary(title: JourneyWords.text("edit")) { editor = .init(kind: .period, record: selectedRecord) }
            } else {
                JourneyPrimary(title: JourneyWords.text("logStart")) {
                    editor = .init(kind: .period, date: min(selected, Date()))
                }
            }
            if let interval { Text(JourneyWords.text("cycleEstimate") + " · " + String(interval) + " " + JourneyWords.text("day")).font(.subheadline.bold()) }
            NavigationLink { JourneyPeriodHistory() } label: {
                JourneyRowLabel(title: JourneyWords.text("periodHistory"), icon: "saat_history_active")
            }.buttonStyle(.plain)
            Text(JourneyWords.text("predictionNote")).font(.footnote)
        }
        .fullScreenCover(item: $editor) { JourneyEditorScreen(route: $0) }
    }
}

private struct JourneyPeriodHistory: View {
    @ObservedObject private var store = PersonalJourneyStore.shared
    @State private var editor: JourneyEditorRoute?
    var body: some View {
        JourneyScreen(title: JourneyWords.text("periodHistory")) {
            let records = store.state.records.filter { $0.kind == .period }.sorted { $0.start > $1.start }
            if records.isEmpty { Text(JourneyWords.text("empty")) }
            ForEach(records) { record in
                JourneyRow(title: record.start + (record.end.map { " – " + $0 } ?? ""), icon: "saat_haid_active") {
                    editor = .init(kind: .period, record: record)
                }
            }
        }.fullScreenCover(item: $editor) { JourneyEditorScreen(route: $0) }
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
    @ObservedObject private var store = PersonalJourneyStore.shared
    var body: some View {
        if page == "gender" { JourneyGenderSheet() }
        else {
            NavigationStack {
                if page == "calendar" { JourneyCalendarView() }
                else if page == "guide", let active = store.state.active { JourneyGuideView(kind: active.kind) }
                else if page.hasPrefix("topic:"), let active = store.state.active,
                        let topic = JourneyWorshipTopic.all(active.kind).first(where: { "topic:" + $0.key == page }) {
                    JourneyTopicDetail(kind: active.kind, topic: topic)
                } else { PersonalJourneyView() }
            }
        }
    }
}

/// Optional, device-local personalization presented after the app opens.
struct JourneyProfilePrompt: View {
    @ObservedObject private var store = PersonalJourneyStore.shared
    let onDone: () -> Void
    @State private var gender: JourneyGender?
    @State private var conditionStep = false
    @State private var editing: JourneyKind?

    private func finish() {
        if !store.state.needsProfilePrompt {
            onDone()
        } else {
            store.setGender(gender ?? .unspecified)
            onDone()
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                Image("JourneyMascot").resizable().scaledToFit()
                    .frame(width: 86, height: 86).frame(maxWidth: .infinity)
                    .accessibilityHidden(true)
                if let editing {
                    Button(JourneyWords.text("back")) { self.editing = nil }
                    Text(JourneyWords.text(editing.nameKey)).font(.title2.bold())
                    JourneyInlineEditor(kind: editing, requireDue: editing == .pregnancy) { ok in if ok { finish() } }
                } else if conditionStep {
                    Text(JourneyWords.text("currentCondition")).font(.title2.bold())
                    Text(JourneyWords.text("journeyIntro")).font(.subheadline)
                    JourneyChoiceRow(title: JourneyWords.text("normal"), selected: false, symbol: "–") { finish() }
                    ForEach(JourneyKind.allCases) { kind in
                        JourneyChoiceRow(title: JourneyWords.text(kind.nameKey), selected: false, icon: kind.journeyIcon) {
                            editing = kind
                        }
                    }
                    Button(JourneyWords.text("skip"), action: finish).frame(maxWidth: .infinity)
                } else {
                    Text(JourneyWords.text("gender")).font(.title2.bold())
                    Text(JourneyWords.text("genderIntro")).font(.subheadline)
                    ForEach([JourneyGender.male, .female, .unspecified], id: \.self) { value in
                        JourneyChoiceRow(title: JourneyWords.text(value == .unspecified ? "noAnswer" : value.rawValue),
                            selected: gender == value, symbol: value.symbol) { gender = value }
                    }
                    JourneyPrimary(title: JourneyWords.text("next")) {
                        if gender == .female {
                            store.setGender(.female, completePrompt: false)
                            conditionStep = true
                        } else { finish() }
                    }.disabled(gender == nil).opacity(gender == nil ? 0.55 : 1)
                }
                Text(JourneyWords.text("privacy")).font(.footnote).foregroundStyle(.secondary)
            }
            .foregroundStyle(JourneyPalette.forest)
            .padding(22)
            .frame(maxWidth: 540).frame(maxWidth: .infinity)
        }
        .background(JourneyPalette.paper.ignoresSafeArea())
        .interactiveDismissDisabled()
    }
}
