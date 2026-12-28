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
                iconName: "ic_sunnah_3d",
                titleKey: "worship_support_title",
                descKey: "worship_support_desc",
                route: "worship-support",
                category: .prayer,
                destinationBuilder: { AnyView(WorshipSupportView()) }
            ),
            // 1. Shalat & Waktu (PRAYER)
            SpiritualToolItem(
                iconName: "ic_qibla_3d",
                titleKey: "tool_qibla_title",
                descKey: "tool_qibla_desc",
                route: "qibla",
                category: .prayer,
                destinationBuilder: { AnyView(QiblaFinderView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_sunnah_3d",
                titleKey: "tool_sunnah_practices_title",
                descKey: "tool_sunnah_practices_desc",
                route: "sunnah-prayer",
                category: .prayer,
                destinationBuilder: { AnyView(SunnahPrayerGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_jamak_3d",
                titleKey: "tool_jamak_guide_title",
                descKey: "tool_jamak_guide_desc",
                route: "jamak-qashar",
                category: .prayer,
                destinationBuilder: { AnyView(JamakQasharGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_radio_3d",
                titleKey: "tool_radio_title",
                descKey: "tool_radio_desc",
                route: "radio",
                category: .prayer,
                destinationBuilder: { AnyView(QuranRadioView()) }
            ),

            // 2. Dzikir & Doa (DHIKR)
            SpiritualToolItem(
                iconName: "ic_doazikir_3d",
                titleKey: "tool_dua_dhikr_title",
                descKey: "tool_dua_dhikr_desc",
                route: "doa-zikir",
                category: .dhikr,
                destinationBuilder: { AnyView(DoaZikirView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_tasbih_3d",
                titleKey: "tool_tasbih_title",
                descKey: "tool_tasbih_desc",
                route: "dhikr",
                category: .dhikr,
                destinationBuilder: { AnyView(DhikrTasbihView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_asmaulhusna_3d",
                titleKey: "tool_asmaul_husna_title",
                descKey: "tool_asmaul_husna_desc",
                route: "asmaul-husna",
                category: .dhikr,
                destinationBuilder: { AnyView(AsmaulHusnaView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_manzil_3d",
                titleKey: "tool_manzil_title",
                descKey: "tool_manzil_desc",
                route: "manzil",
                category: .dhikr,
                destinationBuilder: { AnyView(ManzilView()) }
            ),

            // 3. Fiqih & Panduan (FIQH)
            SpiritualToolItem(
                iconName: "ic_zakat_3d",
                titleKey: "tool_zakah_title",
                descKey: "tool_zakah_desc",
                route: "zakat",
                category: .fiqh,
                destinationBuilder: { AnyView(ZakatCalculatorView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_fidyah_3d",
                titleKey: "tool_fidyah_tracker_title",
                descKey: "tool_fidyah_tracker_desc",
                route: "fidyah",
                category: .fiqh,
                destinationBuilder: { AnyView(FidyahCalculatorView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_faraidh_3d",
                titleKey: "tool_faraidh_title",
                descKey: "tool_faraidh_desc",
                route: "faraidh",
                category: .fiqh,
                destinationBuilder: { AnyView(FaraidhCalculatorView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_hajj_umrah_3d",
                titleKey: "tool_hajj_umrah_title",
                descKey: "tool_hajj_umrah_desc",
                route: "hajj-umrah",
                category: .fiqh,
                destinationBuilder: { AnyView(HajjUmrahGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_jenazah_3d",
                titleKey: "tool_janazah_guide_title",
                descKey: "tool_janazah_guide_desc",
                route: "jenazah",
                category: .fiqh,
                destinationBuilder: { AnyView(JanazahGuideView()) }
            ),
            SpiritualToolItem(
                iconName: "ic_encyclopedia_3d",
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
            ("groupPrayer", "groupPrayerDesc", "saat_salat_active", ["qibla", "sunnah-prayer", "jamak-qashar", "jenazah", "worship-support"]),
            ("groupDhikr", "groupDhikrDesc", "saat_zikir_active", ["doa-zikir", "dhikr", "asmaul-husna", "manzil"]),
            ("groupQuran", "groupQuranDesc", "saat_quran_active", ["radio"]),
            ("groupGuide", "groupGuideDesc", "saat_guide_active", ["hajj-umrah", "encyclopedia"]),
            ("groupFinance", "groupFinanceDesc", "saat_zakat_active", ["zakat", "fidyah", "faraidh"])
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
                Text(languageManager.localize("worship_header_title"))
                    .font(.system(size: 26, weight: .bold)).foregroundStyle(Color(hex: "#142333"))
                Text(JourneyWords.text("ibadahIntro")).font(.subheadline).foregroundStyle(.secondary)
                TextField(languageManager.localize("tool_search_hint"), text: $searchQuery)
                    .padding(14).background(Color(hex: "#E9EED9"), in: RoundedRectangle(cornerRadius: 18))
                if searchQuery.trimmingCharacters(in: .whitespaces).isEmpty {
                    if let active = journey.state.active {
                        Button { journeyPage = "guide" } label: {
                            JourneyBannerContent(record: active, compactGuide: true)
                        }.buttonStyle(.plain)
                        JourneyWorshipSection(kind: active.kind) { key in journeyPage = "topic:" + key }
                    }
                    ZStack(alignment: .topTrailing) {
                        Image("JourneyMascot").resizable().scaledToFit().frame(width: 85, height: 85)
                        VStack(alignment: .leading, spacing: 16) {
                            Text(JourneyWords.text("quickAccess")).font(.title3.bold()).foregroundStyle(.white)
                            HStack(spacing: 8) {
                                if journey.state.active == nil {
                                    shortcut("qibla", icon: "saat_compass_active")
                                    shortcut("doa-zikir", icon: "saat_doa_active")
                                } else {
                                    shortcut("doa-zikir", icon: "saat_doa_active")
                                    shortcut("fidyah", icon: "saat_fidyah_active")
                                }
                            }.padding(.top, 12)
                        }.frame(maxWidth: .infinity, alignment: .leading)
                    }
                    .padding(16)
                    .background(LinearGradient(colors: [Color(hex: "#00643D"), Color(hex: "#03452D")],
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
                                            HStack {
                                                Text(languageManager.localize(tool.titleKey))
                                                Spacer()
                                                Image(systemName: "chevron.right").font(.caption)
                                            }.padding(12)
                                        }.buttonStyle(.plain)
                                    }
                                }
                            }
                            .background(Color.white, in: RoundedRectangle(cornerRadius: 18))
                            .overlay { RoundedRectangle(cornerRadius: 18).stroke(Color(hex: "#EAE4D6")) }
                        }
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
