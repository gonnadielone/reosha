# Reosha Music — Release Log

## v2.5.0 — Reosha Symbol Everywhere

### What changed

**App icon and logo**
- The old triangle-shaped icon is gone from every part of the app.
- Every screen now uses the Reosha symbol (the circle with the library/music note inside) — the same one already used on the bottom navigation tab and the share card.
- Profile screen, recap screens, settings screens, update sheets, welcome screens, TV screens, launch animation, and share images all show the Reosha symbol.
- The notification icon in your status bar now uses the Reosha symbol too.

**GitHub Actions (build system)**
- Release APK builds are now part of CI, so GitHub can build signed release APKs automatically.
- The CodeQL security analysis workflow was cleaned up — it now uses GitHub's default setup, which was already passing.

**Import/export**
- Your export file (`reosha-export-clean.zip`) is ready in your phone's Downloads folder. It contains your full library: 908 songs, 9 playlists, ~21 hours of listening history, settings, and module artwork. Import it from the app's Import & sync screen.

### What stayed the same
- The 4th bottom tab key and the share card already used the Reosha symbol — they were not changed.
- Mochy Music credit is kept intact in the README, in-app About screen, build files, Fastlane description, and NOTICE file (as required by the GPL-3.0 license).
- No paywalls, no ads, no login walls — Reosha stays free.

### About the credit
Reosha Music is a fork of Mochy Music by realidkroo (github.com/realidkroo/mochy-music), which itself is a fork of ViviMusic built on Metrolist. Those credits remain in place.
