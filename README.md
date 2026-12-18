<p align="center">
  <img src="https://github.com/aliiakbarkhan/volt/blob/main/design/readme%20images/Electrified%20Storm%20Over%20Mountain%20Peaks.png" alt="Volt" width="100%">
</p>

<p align="center">
  <img src="design/readme%20images/Volt_Logo_Lightning_Icon.png" alt="Volt icon" width="96">
</p>

<h3 align="center">A minimal, offline-first music player for Android.</h3>

<p align="center">
  No ads. No accounts. No subscriptions. No internet required.<br>
  Volt plays the music already on your phone.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-FFD600?style=flat&logo=kotlin&logoColor=080808" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-FFD600?style=flat&logo=jetpackcompose&logoColor=080808" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Media3%20ExoPlayer-FFD600?style=flat&logo=android&logoColor=080808" alt="Media3 ExoPlayer">
  <img src="https://img.shields.io/badge/Offline-first-080808?style=flat" alt="Offline first">
</p>

<p align="center">
  <img src="design/readme%20images/VOLT__Stormlit_Music_Wallpaper.png" alt="Volt app screens" width="100%">
</p>

## Screenshots

<table>
  <tr>
    <td align="center"><img src="design/readme%20images/Transparent_Music_App_Phone_Mockup.png" width="240" alt="Home"></td>
    <td align="center"><img src="design/readme%20images/Dark_Music_Search_App_on_Gold_Smartphone.png" width="240" alt="Search"></td>
    <td align="center"><img src="design/readme%20images/Solaris_Drift_Music_Player_Cutout.png" width="240" alt="Now Playing"></td>
  </tr>
  <tr>
    <td align="center"><b>Home</b></td>
    <td align="center"><b>Search</b></td>
    <td align="center"><b>Now Playing</b></td>
  </tr>
</table>

## Features

**Library**
- Pick a music folder once with Android's native folder picker (Storage Access Framework). No broad storage permission needed.
- Folder access persists across restarts. Rescan, change or remove the folder at any time.
- Recursive scanning with metadata extraction: title, artist, album, duration and artwork.
- Supports MP3, FLAC, WAV, AAC and OGG.
- Duplicate-safe, incremental rescans. Unreadable or corrupt files are skipped gracefully.
- Browse All Songs, Albums, Artists, Playlists, Liked Songs and Recently Added. Sort by name, artist, album, date added or duration.

**Playback**
- Media3 ExoPlayer with a `MediaSessionService` for background playback.
- Notification, lock-screen and Bluetooth headset controls.
- Play/pause, next/previous, seek, shuffle, repeat one / repeat all, and a playback queue.
- Audio focus handling, with resume after temporary interruptions.
- Persistent mini player above the bottom navigation, synced with the real playback state.

**Organisation**
- Create, rename and delete playlists. Add, remove and reorder songs.
- Like songs from Home, Search, Library, Now Playing and playlists.
- Recently played songs, albums and playlists on Home.
- Real-time local search across songs, artists, albums and playlists.

**Profile and settings**
- Library statistics (songs, albums, artists) and the selected folder.
- Rescan library, playback and theme settings, and clear library data.

## Design

Volt uses a black and yellow theme. Yellow is reserved for active and important elements, and layouts stay spacious, with no extra borders, gradients or shadows.

<p align="center">
  <img src="design/readme%20images/Best.png" alt="Search, Now Playing and Home screens" width="100%">
</p>

| Role | Colour |
|---|---|
| Background | `#080808` |
| Secondary background | `#171717` |
| Accent | `#FFD600` |
| Primary text | `#FFFFFF` |
| Secondary text | `#A3A3A3` |

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM, with separated UI / domain / data layers |
| Playback | AndroidX Media3 ExoPlayer + `MediaSessionService` |
| Database | Room |
| Dependency injection | Hilt |
| Async | Kotlin Coroutines and Flow |
| Navigation | Navigation Compose |
| Images | Coil |
| Folder access | Storage Access Framework |

## Project structure

```
app/src/main/java/.../volt/
├── data/          # Room entities, DAOs, repositories, settings
├── scanner/       # Folder scanning and metadata extraction
├── playback/      # MediaSessionService, player and queue management
├── di/            # Hilt modules
├── ui/
│   ├── components/  # Reusable composables (mini player, song rows, etc.)
│   ├── screens/     # Home, Search, Library, Now Playing, Playlists, Profile
│   ├── navigation/  # Navigation graph and bottom bar
│   └── theme/       # Colours, typography, theme
└── VoltApplication.kt
design/            # Design references and README images
```

> Adjust the package paths above to match the repository.

## Getting started

### Requirements
- Android Studio (latest stable)
- JDK 17
- An Android device or emulator

### Build from source

```bash
git clone https://github.com/aliiakbarkhan/volt.git
cd volt
./gradlew assembleDebug
```

The debug APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

You can also open the project in Android Studio and press **Run**.

### Install on your phone

1. Copy `app-debug.apk` to your phone (USB, cloud drive, or similar).
2. Open the file on your phone and allow **Install unknown apps** for your file manager or browser if prompted.
3. Tap **Install**.

Or with ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Usage

1. Launch Volt and tap **Select Music Folder**.
2. Choose the folder that contains your music. Subfolders are included.
3. Wait for the first scan to finish. Your library is then ready.
4. Tap any song to play it. Music keeps playing when you leave the app or lock the screen.
5. Use **Profile → Rescan** after adding new music.

## Permissions

| Permission | Why |
|---|---|
| Persistable folder URI (SAF) | Read your chosen music folder, with no broad storage access |
| `POST_NOTIFICATIONS` | Show the playback notification on Android 13+ |
| `FOREGROUND_SERVICE` (media playback) | Keep playback running in the background |

Volt makes no network requests and collects no data.

## Known limitations

- Debug builds only. No signed release build is provided yet.
- Scan time on very large libraries depends on how much metadata your files contain.
- Embedded artwork is read from file tags. Folder images such as `cover.jpg` may not be picked up.

> Update this section to reflect what you find while testing.

## Contributing

Issues and pull requests are welcome. For larger changes, please open an issue first to discuss what you'd like to change.

## License

Add a license (for example MIT) and a `LICENSE` file, then reference it here.
