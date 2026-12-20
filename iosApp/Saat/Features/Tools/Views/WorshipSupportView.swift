import Foundation
import SwiftUI

/// Kept outside shared defaults and excluded from device backups.
private actor WorshipChoiceStore {
    private func fileURL() throws -> URL {
        let base = try FileManager.default.url(
            for: .applicationSupportDirectory, in: .userDomainMask,
            appropriateFor: nil, create: true
        )
        var directory = base.appendingPathComponent("PrivateWorship", isDirectory: true)
        try FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)
        var values = URLResourceValues()
        values.isExcludedFromBackup = true
        try directory.setResourceValues(values)
        return directory.appendingPathComponent("choice")
    }

    func read() throws -> Bool {
        let url = try fileURL()
        guard FileManager.default.fileExists(atPath: url.path) else { return false }
        let data = try Data(contentsOf: url)
        guard data == Data("1".utf8) else { throw CocoaError(.fileReadCorruptFile) }
        return true
    }

    func save(_ enabled: Bool) throws {
        let url = try fileURL()
        if enabled {
            try Data("1".utf8).write(to: url, options: [.atomic, .completeFileProtection])
        } else if FileManager.default.fileExists(atPath: url.path) {
            try FileManager.default.removeItem(at: url)
        }
    }
}

struct WorshipSupportView: View {
    @State private var store = WorshipChoiceStore()
    @State private var choice: Bool?
    @State private var busy = false
    @State private var failed = false
    @State private var confirmingDelete = false

    var body: some View {
        Form {
            Section {
                Text(AppCopy.t("worship_support_desc"))
                Text(AppCopy.t("worship_support_privacy"))
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
            if let choice {
                Section {
                    Toggle(AppCopy.t("worship_support_toggle"), isOn: Binding(
                        get: { choice },
                        set: { value in
                            if value { save(true) } else { confirmingDelete = true }
                        }
                    ))
                    .disabled(busy)
                    Text(AppCopy.t("worship_support_options"))
                        .foregroundStyle(.secondary)
                    if choice {
                        Button(AppCopy.t("worship_support_clear"), role: .destructive) {
                            confirmingDelete = true
                        }
                        .disabled(busy)
                    }
                }
            }
            if failed {
                Section {
                    Text(AppCopy.t("worship_support_error")).foregroundStyle(.red)
                    if choice == nil {
                        Button(AppCopy.t("retry")) { Task { await load() } }
                    }
                }
            }
        }
        .navigationTitle(AppCopy.t("worship_support_title"))
        .task { await load() }
        .confirmationDialog(
            AppCopy.t("worship_support_clear"), isPresented: $confirmingDelete,
            titleVisibility: .visible
        ) {
            Button(AppCopy.t("worship_support_clear"), role: .destructive) { save(false) }
            Button(AppCopy.t("cancel"), role: .cancel) {}
        }
    }

    @MainActor private func load() async {
        guard !busy else { return }
        busy = true
        defer { busy = false }
        do {
            choice = try await store.read()
            failed = false
        } catch {
            failed = true
        }
    }

    private func save(_ value: Bool) {
        guard !busy else { return }
        busy = true
        Task { @MainActor in
            defer { busy = false }
            do {
                try await store.save(value)
                choice = value
                failed = false
            } catch {
                failed = true
            }
        }
    }
}
