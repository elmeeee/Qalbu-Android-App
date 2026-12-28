//
//  SpiritualToolsView.swift
//  Saat
//
//  Created by Sufiandy Elmy on 09/10/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import SwiftUI

enum ToolCategory: String, CaseIterable, Identifiable {
    case all
    case prayer
    case dhikr
    case fiqh

    var id: String { rawValue }

    @MainActor
    func localizedTitle(_ lang: AppLanguageManager) -> String {
        switch self {
        case .all: return lang.localize("tool_category_all")
        case .prayer: return lang.localize("tool_category_prayer")
        case .dhikr: return lang.localize("tool_category_dhikr")
        case .fiqh: return lang.localize("tool_category_fiqh")
        }
    }
}

private struct SpiritualToolItem: Identifiable {
    var id: String { route }
    let iconName: String
    let titleKey: String
    let descKey: String
    let route: String
    let category: ToolCategory
    let destinationBuilder: () -> AnyView
}

struct SpiritualToolsView: View {
    @ObservedObject private var journey = PersonalJourneyStore.shared
    @State private var journeyPage: String?
    @ObservedObject private var languageManager = AppLanguageManager.shared
    @State private var searchQuery: String = ""
    @State private var selectedCategory: ToolCategory = .all

    private var allTools: [SpiritualToolItem] {
        [
            SpiritualToolItem(
                iconName: "worship_ui_worship",
                titleKey: "worship_support_title",
                descKey: "worship_support_desc",
                route: "worship-support",
                category: .prayer,
                destinationBuilder: { AnyView(WorshipSupportView()) }
            ),
            // 1. Shalat & Waktu (PRAYER)
            SpiritualToolItem(
                iconName: "worship_ui_compass",
                titleKey: "tool_qibla_title",
                descKey: "tool_qibla_desc",
                route: "qibla",
                category: .prayer,
                destinationBuilder: { AnyView(QiblaFinderView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_sunnah",
                titleKey: "tool_sunnah_practices_title",
                descKey: "tool_sunnah_practices_desc",
                route: "sunnah-prayer",
                category: .prayer,
                destinationBuilder: { AnyView(SunnahPrayerGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_jamak",
                titleKey: "tool_jamak_guide_title",
                descKey: "tool_jamak_guide_desc",
                route: "jamak-qashar",
                category: .prayer,
                destinationBuilder: { AnyView(JamakQasharGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_radio",
                titleKey: "tool_radio_title",
                descKey: "tool_radio_desc",
                route: "radio",
                category: .prayer,
                destinationBuilder: { AnyView(QuranRadioView()) }
            ),

            // 2. Dzikir & Doa (DHIKR)
            SpiritualToolItem(
                iconName: "worship_ui_doa",
                titleKey: "tool_dua_dhikr_title",
                descKey: "tool_dua_dhikr_desc",
                route: "doa-zikir",
                category: .dhikr,
                destinationBuilder: { AnyView(DoaZikirView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_zikir",
                titleKey: "tool_tasbih_title",
                descKey: "tool_tasbih_desc",
                route: "dhikr",
                category: .dhikr,
                destinationBuilder: { AnyView(DhikrTasbihView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_asmaul",
                titleKey: "tool_asmaul_husna_title",
                descKey: "tool_asmaul_husna_desc",
                route: "asmaul-husna",
                category: .dhikr,
                destinationBuilder: { AnyView(AsmaulHusnaView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_manzil",
                titleKey: "tool_manzil_title",
                descKey: "tool_manzil_desc",
                route: "manzil",
                category: .dhikr,
                destinationBuilder: { AnyView(ManzilView()) }
            ),

            // 3. Fiqih & Panduan (FIQH)
            SpiritualToolItem(
                iconName: "worship_ui_zakat",
                titleKey: "tool_zakah_title",
                descKey: "tool_zakah_desc",
                route: "zakat",
                category: .fiqh,
                destinationBuilder: { AnyView(ZakatCalculatorView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_fidyah",
                titleKey: "tool_fidyah_tracker_title",
                descKey: "tool_fidyah_tracker_desc",
                route: "fidyah",
                category: .fiqh,
                destinationBuilder: { AnyView(FidyahCalculatorView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_faraidh",
                titleKey: "tool_faraidh_title",
                descKey: "tool_faraidh_desc",
                route: "faraidh",
                category: .fiqh,
                destinationBuilder: { AnyView(FaraidhCalculatorView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_hajj",
                titleKey: "tool_hajj_umrah_title",
                descKey: "tool_hajj_umrah_desc",
                route: "hajj-umrah",
                category: .fiqh,
                destinationBuilder: { AnyView(HajjUmrahGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_jenazah",
                titleKey: "tool_janazah_guide_title",
                descKey: "tool_janazah_guide_desc",
                route: "jenazah",
                category: .fiqh,
                destinationBuilder: { AnyView(JanazahGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "worship_ui_encyclopedia",
                titleKey: "tool_encyclopedia_title",
                descKey: "tool_encyclopedia_desc",
                route: "encyclopedia",
                category: .fiqh,
                destinationBuilder: { AnyView(EncyclopediaGuideView()) }
            )
        ]
    }

    private var filteredTools: [SpiritualToolItem] {
        allTools.filter { tool in
            let matchesCategory = (selectedCategory == .all || tool.category == selectedCategory)
            if searchQuery.trimmingCharacters(in: .whitespaces).isEmpty {
                return matchesCategory
            }
            let query = searchQuery.trimmingCharacters(in: .whitespaces).lowercased()
            let title = languageManager.localize(tool.titleKey).lowercased()
            let desc = languageManager.localize(tool.descKey).lowercased()
            return matchesCategory && (title.contains(query) || desc.contains(query))
        }
    }

    @State private var expandedGroup: String?

    private var sections: [(String, String, String, [String])] {
        [
            ("groupPrayer", "groupPrayerDesc", "worship_ui_salat", ["qibla", "sunnah-prayer", "jamak-qashar", "jenazah", "worship-support"]),
            ("groupDhikr", "groupDhikrDesc", "worship_ui_zikir", ["doa-zikir", "dhikr", "asmaul-husna", "manzil"]),
            ("groupQuran", "groupQuranDesc", "worship_ui_quran", ["radio"]),
            ("groupGuide", "groupGuideDesc", "worship_ui_guide", ["hajj-umrah", "encyclopedia"]),
            ("groupFinance", "groupFinanceDesc", "worship_ui_zakat", ["zakat", "fidyah", "faraidh"])
        ]
    }

    private func shortcut(_ route: String, icon: String) -> some View {
        Group {
            if let tool = allTools.first(where: { $0.route == route }) {
                NavigationLink(destination: tool.destinationBuilder()) {
                    HStack(spacing: 6) {
                        Image(icon).resizable().scaledToFit().frame(width: 24, height: 24)
                        Text(languageManager.localize(tool.titleKey)).font(.system(size: 13, weight: .semibold))
                    }
                    .foregroundStyle(Color(hex: "#142333"))
                    .frame(maxWidth: .infinity).padding(10)
                    .background(Color(hex: "#FFF7EB"), in: RoundedRectangle(cornerRadius: 16))
                }.buttonStyle(.plain)
            }
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                ZStack(alignment: .topTrailing) {
                    Image("JourneyLeaves").resizable().scaledToFit()
                        .frame(width: 62, height: 48).accessibilityHidden(true)
                    VStack(alignment: .leading, spacing: 2) {
                        Text(languageManager.localize("worship_header_title"))
                            .font(.system(size: 28, weight: .bold)).foregroundStyle(Color(hex: "#142333"))
                        Text(JourneyWords.text("ibadahIntro")).font(.subheadline).foregroundStyle(.secondary)
                    }.frame(maxWidth: .infinity, alignment: .leading).padding(.trailing, 55)
                }
                TextField(languageManager.localize("tool_search_hint"), text: $searchQuery)
                    .padding(14).glassEffect(.regular, in: RoundedRectangle(cornerRadius: 18))
                if searchQuery.trimmingCharacters(in: .whitespaces).isEmpty {
                    if let active = journey.state.active {
                        Button { journeyPage = "guide" } label: {
                            JourneyBannerContent(record: active, compactGuide: true)
                        }.buttonStyle(.plain)

                    }

                    ZStack(alignment: .topTrailing) {
                        Image(journey.state.active == nil ? "JourneyMascot" : "JourneyLeaves")
                            .resizable().scaledToFit()
                            .frame(width: journey.state.active == nil ? 78 : 42,
                                   height: journey.state.active == nil ? 78 : 34)
                        VStack(alignment: .leading, spacing: 16) {
                            Text(JourneyWords.text("quickAccess")).font(.title3.bold())
                                .foregroundStyle(journey.state.active == nil ? Color.white : Color(hex: "#142333"))
                                .frame(maxWidth: .infinity, minHeight: journey.state.active == nil ? 68 : 34, alignment: .leading)
                            HStack(spacing: 8) {
                                if journey.state.active == nil {
                                    shortcut("qibla", icon: "worship_ui_compass")
                                    shortcut("doa-zikir", icon: "worship_ui_doa")
                                } else {
                                    shortcut("doa-zikir", icon: "worship_ui_doa")
                                    shortcut("fidyah", icon: "worship_ui_fidyah")
                                }
                            }.padding(.top, 12)
                        }.frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .padding(16)
                    .background(LinearGradient(colors: journey.state.active == nil
                        ? [Color(hex: "#126346"), Color(hex: "#235F47")]
                        : [Color(hex: "#E7EEDD"), Color(hex: "#DCE8C7")],
                        startPoint: .leading, endPoint: .trailing), in: RoundedRectangle(cornerRadius: 24))
                }
                if filteredTools.isEmpty {
                    Text(languageManager.localize("tool_search_empty")).foregroundStyle(.secondary).padding(20)
                } else {
                    ForEach(sections, id: \.0) { key, description, icon, routes in
                        let tools = routes.compactMap { route in filteredTools.first { $0.route == route } }
                        if !tools.isEmpty {
                            VStack(spacing: 0) {
                                Button {
                                    if tools.count == 1 { expandedGroup = key }
                                    else { expandedGroup = expandedGroup == key ? nil : key }
                                } label: {
                                    HStack(spacing: 12) {
                                        Image(icon).resizable().scaledToFit().frame(width: 36, height: 36)
                                        VStack(alignment: .leading, spacing: 2) {
                                            Text(JourneyWords.text(key)).font(.system(size: 17, weight: .bold))
                                            Text(JourneyWords.text(description)).font(.system(size: 12)).foregroundStyle(.secondary)
                                        }
                                        Spacer()
                                        Image(systemName: expandedGroup == key ? "chevron.down" : "chevron.right").font(.caption.bold())
                                    }.foregroundStyle(Color(hex: "#142333")).padding(12)
                                }.buttonStyle(.plain)
                                if expandedGroup == key || !searchQuery.isEmpty {
                                    ForEach(tools) { tool in
                                        Divider()
                                        NavigationLink(destination: tool.destinationBuilder()) {
                                            HStack(spacing: 12) {
                                                Image(tool.iconName).resizable().scaledToFit()
                                                    .frame(width: 32, height: 32).accessibilityHidden(true)
                                                VStack(alignment: .leading, spacing: 2) {
                                                    Text(languageManager.localize(tool.titleKey))
                                                        .foregroundStyle(Color(hex: "#142333"))
                                                    Text(languageManager.localize(tool.descKey))
                                                        .font(.caption).foregroundStyle(.secondary)
                                                }
                                                Spacer()
                                                Image(systemName: "chevron.right").font(.caption).foregroundStyle(.secondary)
                                            }.padding(12)
                                        }.buttonStyle(.plain)
                                    }
                                }
                            }
                            .background(Color(hex: "#FFF9F1"), in: RoundedRectangle(cornerRadius: 18))
                            .overlay { RoundedRectangle(cornerRadius: 18).stroke(Color(hex: "#EAE4D6")) }
                        }
                    }
                }
                if searchQuery.trimmingCharacters(in: .whitespaces).isEmpty {
                    WorshipEditorialView(kind: journey.state.active?.kind) { route in
                        allTools.first(where: { $0.route == route })?.destinationBuilder()
                    }
                    if let active = journey.state.active {
                        JourneyWorshipSection(kind: active.kind) { key in journeyPage = "topic:" + key }
                    }
                    if journey.state.gender == .female {
                        Button(JourneyWords.text("setupCondition")) { journeyPage = "manage" }
                            .font(.subheadline.weight(.semibold))
                    }
                }
            }
            .padding(.horizontal, 20).padding(.top, 24).padding(.bottom, 110)
            .frame(maxWidth: 640).frame(maxWidth: .infinity)
        }
        .background(SaatTokens.Colors.homeBg.ignoresSafeArea())
        .fullScreenCover(isPresented: Binding(get: { journeyPage != nil }, set: { if !$0 { journeyPage = nil } })) {
            JourneySheet(page: journeyPage ?? "guide")
        }
        .navigationBarHidden(true)
    }
}
