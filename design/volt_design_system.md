---
name: "Volt — Offline Music Player"
description: "A restrained, high-contrast black and electric yellow design system for an ad-free, offline-first Android music player."
---

## Overview

Volt is a personal, completely offline Android music player built around local folder scanning and distraction-free listening. The interface prioritizes clarity, generous breathing room, and tactile simplicity over visual noise. Album artwork serves as the primary source of color and visual richness against a disciplined monochrome canvas.

The design follows a **Minimalist Dark** aesthetic: deep black grounds, dark charcoal secondary surfaces, crisp white typography, muted grey metadata, and electric yellow reserved exclusively for active states, playback progress, favorite indicators, and primary interactive controls.

**Do's and Don'ts:**
- **Do** use `#080808` as the primary screen background and `#171717` for secondary cards, list containers, and the persistent mini-player.
- **Do** reserve `#FFD600` strictly for active navigation items, playback progress bars, play/pause primary actions, active shuffle/repeat/like states, and active filter pills.
- **Do** keep album artwork square or subtly rounded (`rounded-sm` or `rounded`) as the dominant visual element.
- **Don't** introduce any additional accent colors, gradients, colorful cards, glassmorphism, backdrop blurs, or drop shadows.
- **Don't** add advertisements, subscription banners, upgrade prompts, or social sharing clutter.
- **Don't** use oversized display headings; rely on clean medium and semibold weights for hierarchy.

## Colors

The palette is strictly constrained to five core tones to maintain a calm, focused listening environment.

- **Primary (`#FFD600`):** Electric Yellow. Used sparingly for active navigation states, playback progress, active toggles (shuffle, repeat, favorite), and primary action buttons. Paired with Deep Black (`#080808`) text/icons.
- **Surface (`#080808`):** Deep Black. The foundational canvas for all screens.
- **Surface Container (`#171717`):** Dark Charcoal. Used for elevated cards, search bars, settings groups, and the persistent mini-player.
- **On-Surface (`#FFFFFF`):** Pure White. Primary headings, track titles, and active labels.
- **On-Surface Variant (`#A3A3A3`):** Muted Grey. Artist names, track durations, folder paths, and inactive navigation items.

```yaml
colors:
  primary: "#FFD600"
  on-primary: "#080808"
  secondary: "#171717"
  on-secondary: "#FFFFFF"
  tertiary: "#A3A3A3"
  on-tertiary: "#080808"
  surface: "#080808"
  on-surface: "#FFFFFF"
  surface-container: "#171717"
  on-surface-container: "#FFFFFF"
  on-surface-variant: "#A3A3A3"
  outline: "#262626"
```

## Typography

**Inter** is used across all roles for its clean geometric proportions, open counters, and legibility at small mobile sizes. Headings use medium (`500`) and semibold (`600`) weights without oversized display scales. Numeric timestamps, track counts, and storage metrics use `tabular-nums` for clean alignment.

```yaml
typography:
  headline-lg:
    fontFamily: "Inter"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: -0.3px
  headline-md:
    fontFamily: "Inter"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: -0.2px
  title-lg:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: -0.1px
  title-md:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0px
  body-md:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0px
  label-md:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.1px
  label-sm:
    fontFamily: "Inter"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.2px
```

## Layout & Spacing

Designed for modern Android smartphones (`390px` viewport width) with generous `20px` horizontal page margins and a strict `4px` / `8px` spacing grid. Sections are separated by `24px`–`32px` vertical gaps rather than heavy dividers. All screens using the main app shell reserve bottom clearance for both the persistent mini-player (`64px`) and the 4-tab bottom navigation bar (`64px`).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
  page-margin: 20px
```

## Elevation & Depth

Volt is completely flat and shadow-free. Hierarchy is communicated strictly through surface contrast—stepping from `#080808` background to `#171717` charcoal containers—alongside generous whitespace and clear typographic weight. No drop shadows, glowing blurs, or glassmorphic translucency are used.

## Shapes

Corner radii are restrained and consistent: `4px` for compact thumbnails and progress tracks, `8px` for standard album artwork and list cards, `12px` for larger containers and search bars, and `9999px` (pill) for primary play buttons and filter chips.

```yaml
rounded:
  sm: 4px
  DEFAULT: 8px
  md: 12px
  lg: 16px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are immediate and crisp, honoring Android tactile responsiveness. Interactive state changes (like toggles, tab switches, and play/pause states) complete in `120ms`. Sheet or player transitions decelerate smoothly over `240ms`.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Copy is concise, direct, and respectful of the user's ownership of their music.
- **Tone:** Calm, utilitarian, personal ("Good evening", "1,248 tracks on device", "Scan folder").
- **Capitalisation:** Sentence case for headings, settings labels, and action buttons.
- **Terminology:** Always refer to local files as "tracks", "albums", "artists", "playlists", and "music folder". Never use streaming, cloud, or subscription terminology.
- **Numbers:** Track durations (`3:42`), counts (`1,248 songs`), and storage (`18.4 GB`) use `tabular-nums`.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Searchbar** → `@components/searchbar.html` — `searchbar-standard`, `searchbar-with-suggestions`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
