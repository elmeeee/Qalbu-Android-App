//
//  PrayerNotificationSoundProvider.swift
//  Saat
//
//  Notification sounds must be 30 seconds or shorter and live in Library/Sounds.
//  The bundled adhan files are 2.5-4.5 minutes and sit in a sub-folder, so iOS
//  silently fell back to the default tone. This provider exports a 28-second
//  linear PCM clip once and reuses it for every later notification.
//

import AVFoundation
import Foundation
import UserNotifications

enum PrayerNotificationSoundProvider {
    private static let maxClipSeconds: Double = 28

    static func sound(forAdhanNamed name: String) async -> UNNotificationSound {
        guard let source = bundledAdhanURL(named: name) else { return .default }

        let clipName = "\(name)_notif.caf"
        let clipURL = soundsDirectory().appendingPathComponent(clipName)

        if FileManager.default.fileExists(atPath: clipURL.path) == false {
            do {
                try await Task.detached(priority: .utility) {
                    try exportClip(from: source, to: clipURL, seconds: maxClipSeconds)
                }.value
            } catch {
                return .default
            }
        }
        return UNNotificationSound(named: UNNotificationSoundName(rawValue: clipName))
    }

    nonisolated private static func bundledAdhanURL(named name: String) -> URL? {
        Bundle.main.url(forResource: name, withExtension: "mp3", subdirectory: "adhan")
            ?? Bundle.main.url(forResource: name, withExtension: "mp3")
    }

    nonisolated private static func soundsDirectory() -> URL {
        let library = FileManager.default.urls(for: .libraryDirectory, in: .userDomainMask)[0]
        return library.appendingPathComponent("Sounds", isDirectory: true)
    }

    nonisolated private static func exportClip(from source: URL, to destination: URL, seconds: Double) throws {
        try FileManager.default.createDirectory(
            at: destination.deletingLastPathComponent(),
            withIntermediateDirectories: true
        )

        let input = try AVAudioFile(forReading: source)
        let format = input.processingFormat
        let frameTotal = min(input.length, AVAudioFramePosition(format.sampleRate * seconds))

        let settings: [String: Any] = [
            AVFormatIDKey: kAudioFormatLinearPCM,
            AVSampleRateKey: format.sampleRate,
            AVNumberOfChannelsKey: format.channelCount,
            AVLinearPCMBitDepthKey: 16,
            AVLinearPCMIsFloatKey: false,
            AVLinearPCMIsBigEndianKey: false
        ]
        let output = try AVAudioFile(forWriting: destination, settings: settings)

        guard let buffer = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: 32_768) else {
            throw CocoaError(.fileWriteUnknown)
        }

        var written: AVAudioFramePosition = 0
        while written < frameTotal {
            let remaining = frameTotal - written
            let toRead = AVAudioFrameCount(min(AVAudioFramePosition(buffer.frameCapacity), remaining))
            try input.read(into: buffer, frameCount: toRead)
            if buffer.frameLength == 0 { break }
            try output.write(from: buffer)
            written += AVAudioFramePosition(buffer.frameLength)
        }
    }
}
