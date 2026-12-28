import SwiftUI

private struct WorshipReading: Decodable, Identifiable {
    struct Copy: Decodable {
        let title: String
        let body: String
        let action: String
    }
    let id: String
    let contexts: [String]
    let route: String
    let icon: String
    let source: String
    let ref: String
    let locales: [String: Copy]

    @MainActor var copy: Copy? {
        let code: String
        switch AppLanguageManager.shared.currentLanguage {
        case .indonesian: code = "id"
        case .english: code = "en"
        case .malay: code = "ms"
        }
        return locales[code]
    }
}

private enum WorshipCatalog {
    struct Document: Decodable { let cards: [WorshipReading] }
    static let cards: [WorshipReading] = {
        guard let url = Bundle.main.url(forResource: "worship_content", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let document = try? JSONDecoder().decode(Document.self, from: data) else { return [] }
        return document.cards
    }()
}

struct WorshipEditorialView: View {
    let kind: JourneyKind?
    let destination: (String) -> AnyView?
    @State private var showing = false
    @State private var selected: WorshipReading?

    private var context: String { kind?.rawValue ?? "general" }
    var body: some View {
        if let featured = WorshipCatalog.cards.first(where: { $0.contexts.contains(context) }), let copy = featured.copy {
            VStack(alignment: .leading, spacing: 10) {
                HStack {
                    Text(JourneyWords.text("readingTitle")).font(.title3.bold())
                    Spacer()
                    Button(JourneyWords.text("readAll")) { selected = nil; showing = true }
                        .font(.subheadline.weight(.semibold))
                }
                Button { selected = featured; showing = true } label: {
                    HStack(spacing: 14) {
                        Image("worship_ui_" + featured.icon).resizable().scaledToFit()
                            .frame(width: 32, height: 32).frame(width: 52, height: 52)
                            .background(.white.opacity(0.65), in: RoundedRectangle(cornerRadius: 17))
                        VStack(alignment: .leading, spacing: 4) {
                            Text(copy.title).font(.headline)
                            Text(featured.ref).font(.caption).foregroundStyle(.secondary)
                        }
                        Spacer()
                        Image(systemName: "chevron.right").font(.caption.bold())
                    }
                    .padding(16).foregroundStyle(Color(hex: "#173D2B"))
                    .background(LinearGradient(colors: [Color(hex: "#FFFAEF"), Color(hex: "#E1EBD6")],
                        startPoint: .topLeading, endPoint: .bottomTrailing), in: RoundedRectangle(cornerRadius: 24))
                }.buttonStyle(.plain)
            }
            .sheet(isPresented: $showing) {
                NavigationStack {
                    ScrollView {
                        VStack(alignment: .leading, spacing: 16) {
                            if let card = selected, let text = card.copy {
                                Image("worship_ui_" + card.icon).resizable().scaledToFit().frame(width: 48, height: 48)
                                Text(text.title).font(.title2.bold())
                                Text(text.body).font(.body)
                                if let url = URL(string: card.source) {
                                    Link(card.ref, destination: url).font(.subheadline.weight(.semibold))
                                }
                                if let view = destination(card.route) {
                                    NavigationLink(destination: view) { Text(text.action).font(.headline) }
                                }
                            } else {
                                ForEach(WorshipCatalog.cards) { card in
                                    if let text = card.copy {
                                        Button { selected = card } label: {
                                            HStack(spacing: 12) {
                                                Image("worship_ui_" + card.icon).resizable().scaledToFit().frame(width: 30, height: 30)
                                                Text(text.title).multilineTextAlignment(.leading)
                                                Spacer()
                                                Image(systemName: "chevron.right").font(.caption)
                                            }.padding(.vertical, 8)
                                        }.buttonStyle(.plain)
                                    }
                                }
                            }
                        }.padding(20).frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .navigationTitle(JourneyWords.text("readingTitle"))
                    .navigationBarTitleDisplayMode(.inline)
                    .toolbar {
                        ToolbarItem(placement: .cancellationAction) {
                            Button(JourneyWords.text("close")) { showing = false }
                        }
                        if selected != nil {
                            ToolbarItem(placement: .primaryAction) {
                                Button(JourneyWords.text("readAll")) { selected = nil }
                            }
                        }
                    }
                }
            }
        }
    }
}
