# Decisions

Settled choices for this project. Follow them unless Fahim changes one.

## Updates and releases
- **No app store.** The app updates itself from `release/latest.json` on `main`. Pushing a new `latest.json` publishes the update.
- **Install only when the user taps Install, on the home screen.** Never install silently and never prompt on the timer screen: installing closes the app mid-speech.
- **Every release is signed with the same key** (`keystore.properties`, kept out of git). A different key makes Android refuse the update.
- **Each release:** bump `versionCode` and `versionName`, put `PrepTime-X.Y.apk` in `release/` and delete the previous APK, update `latest.json`, `CHANGELOG.md` and the README "What's new" section, then create GitHub release `vX.Y` with the APK attached.
- **Next release (after v1.2):** the release notes must link the Discord bot repo (https://github.com/mahtamun-hoque-fahim/prep-time-bot) and the finalized website. Ask Fahim for the website URL.

## Repo
- **License:** MIT.
- **Commits:** no Claude co-author or attribution lines.

## Discord bot
- **Separate repo:** `prep-time-bot`. It shares no code with this app; it ports the timer rules from `SpeakerClock` and `TimerController`.
- **Controls:** slash commands set up templates and start a round; buttons on the timer message handle everything during the round, the same actions as the app's taps.
- **Phone-only features are left out of the bot:** themes, volume raising, the notification pill.
