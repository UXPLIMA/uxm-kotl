<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmKotl: King of the Ladder for any lobby" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-kotl/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-kotl%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-kotl/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-kotl/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmKotl** runs King of the Ladder: players climb to a plate, whoever stands on it is king, and the others knock
them off with a stick. The time each player holds the crown, their longest reign, their claims and their kills are
kept and ranked on boards. Every arena, window and line a player reads is a plain file, in seven languages.

One jar, nothing else required.

**[Download](https://github.com/UXPLIMA/uxm-kotl/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmkotl)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-kotl/issues)**

## What it does

### Take the plate

<img src="docs/images/king.jpg" alt="A player standing on the gold plate at the top of a stone pyramid with a gold ring of particles around their head" width="100%">

Stepping on the plate of an empty throne makes the player king, with a gold ring over their head. A new king is
protected for a moment, then the crown changes hands to whoever stands on the plate next. Every player gets a
knockback stick, and walking into the arena is enough to join.

### Any tower is an arena

<img src="docs/images/editor.jpg" alt="The arena editor with the second corner of the box hovered, showing where it is now" width="100%">

`/uxmkotl create <arena>` writes a new arena. Its box, plate, spawn and exit are set in the editor window or from
chat, with `here` taking the block you stand on. Each arena is one file under `arenas/`, and a server can run as many
as it likes.

### Kept and ranked

Time held, longest reign, crowns taken and players knocked off are kept per player. `/kotl stats` shows a record,
`/kotl top` the boards for all time, this month, this week and today, and placeholders name the current king of any
arena. A claim and a kill can pay rewards.

## Install

Download `uxmKotl-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-kotl/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmkotl).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
