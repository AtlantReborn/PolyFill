<div align="center">

<img src="docs/banner.png" alt="PolyFill: server UI that stays on screen with shaders on" width="100%">

<br><br>

![Minecraft](https://img.shields.io/badge/Minecraft-1.21_–_26.1-F26A00?style=for-the-badge&labelColor=1C1613)
![Loader](https://img.shields.io/badge/Loader-Fabric-F26A00?style=for-the-badge&labelColor=1C1613)
![Side](https://img.shields.io/badge/Side-Client-F26A00?style=for-the-badge&labelColor=1C1613)
[![License](https://img.shields.io/badge/License-GPL--3.0-F26A00?style=for-the-badge&labelColor=1C1613)](LICENSE)
[![Built with Claude Code](https://img.shields.io/badge/Built_with-Claude_Code-F26A00?style=for-the-badge&labelColor=1C1613&logo=claude&logoColor=white)](#how-its-made)

**English** · [Русский](README.ru.md)

[Install](#install) · [FAQ](#faq)

</div>

---

[AtlantWorld](https://atlantworld.com) has its own HUD, menus and minimap. Turn on a shader pack
and all of it disappears from your screen.

**PolyFill brings the interface back**, so you can play on AtlantWorld with the shaders you like.

## What you get

| | Iris + shader pack | Iris + shader pack + PolyFill |
|---|:---:|:---:|
| HUD | ✗ | ✓ |
| Menus and the items in them | ✗ | ✓ |
| Menu cursor | ✗ | ✓ |
| Minimap | ✗ | ✓ |
| Player body in the UI | ✗ | ✓ |
| Vehicle headlights, neon and beacons | ✗ | ✓ [*](#vehicle-lights) |

- **Any shader pack.** Nothing is tuned for a particular one.
- **The same picture.** The shader pack's fog, bloom and tone mapping never touch the interface.
- **No lag behind the server.** New menus appear without a mod update.
- **Out of the way.** With shaders off the game looks exactly as it does without the mod.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16 or newer.
2. Put the jar for your game version into the `mods` folder, next to [Iris](https://modrinth.com/mod/iris).

| Minecraft | File |
|---|---|
| 1.21, 1.21.1 | `polyfill-…+1.21.1.jar` |
| 1.21.2, 1.21.3 | `polyfill-…+1.21.3.jar` |
| 1.21.4 | `polyfill-…+1.21.4.jar` |
| 1.21.5 | `polyfill-…+1.21.5.jar` |
| 1.21.6, 1.21.7, 1.21.8 | `polyfill-…+1.21.8.jar` |
| 1.21.9, 1.21.10 | `polyfill-…+1.21.10.jar` |
| 1.21.11 | `polyfill-…+1.21.11.jar` |
| 26.1, 26.1.1, 26.1.2 | `polyfill-…+26.1.2.jar` |

PolyFill itself does not need Fabric API.

<a id="vehicle-lights"></a>

> **Vehicle lights** work on 1.21, 1.21.1, 1.21.4, 1.21.11 and 26.1. On the other versions the mod only
> brings back the UI.

## FAQ

<details>
<summary><b>Do I need it if I play without shaders?</b></summary>

No. Without a shader pack the server UI already works, and the mod changes nothing.
</details>

<details>
<summary><b>Does it show anything the server did not send?</b></summary>

No. It only brings back what you already see without shaders: the server interface and vehicle lights.
</details>

<details>
<summary><b>The UI is still missing. What should I check?</b></summary>

Make sure the server resource pack is accepted and loaded. If the UI works with shaders off and not with shaders on, open an
[issue](https://github.com/AtlantReborn/PolyFill/issues) with the shader pack name and `latest.log`.
</details>

<details>
<summary><b>Does it work with OptiFine?</b></summary>

No, only with Iris.
</details>

## How it's made

PolyFill is made by the AtlantWorld team together with the AI assistant
[Claude Code](https://claude.com/claude-code). It wrote a substantial part of the code and the texts, and drew the
logo and the banner. Commits it took part in list Claude as a co-author.

## License

[GPL-3.0](LICENSE). The AtlantWorld name and logo belong to AtlantWorld.

<sub>Not an official Minecraft product. Not affiliated with Mojang, Microsoft or the Iris project.</sub>
