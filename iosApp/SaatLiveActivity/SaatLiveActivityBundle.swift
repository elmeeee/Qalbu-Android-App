//
//  SaatLiveActivityBundle.swift
//  SaatLiveActivity
//
//  Created by Elmee on 26/06/2026.
//  Copyright © 2026 Elmee. All rights reserved.
//

import SwiftUI
import WidgetKit

@main
struct SaatLiveActivityBundle: WidgetBundle {
    var body: some Widget {
        PrayerHomeWidget()
        PrayerCountdownLiveActivity()
        QuranPlaybackLiveActivity()
    }
}

