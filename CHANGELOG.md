# Changelog

## [v1.2] — 2026-11-30

### Added
- Automatic updates: the app checks `release/latest.json` on launch, downloads a newer APK in the background and offers Install on the home screen (ede2350)

## [v1.1] — 2026-11-01

### Added
- Live countdown pill in the status bar (Android 16 Live Update), notification permission prompt (afdcb6f)
- Time-only status pill, shown immediately, accent tint while the bell rings (244378c)

## [v1.0] — 2026-10-30

### Added
- Speaker clock, timer controller, templates and settings storage
- Template editor, home screen, theme picker
- Timer screen with bell and foreground service
- Launcher icon, blue launch screen, signed and minified release build

### Fixed
- Persist alarm volume, guard double back, non-sticky service, bell fallback (bd1e3b6)
