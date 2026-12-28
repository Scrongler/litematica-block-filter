<p align="center">
  <img src="src/main/resources/assets/litematica-block-filter/icon.png" width="128" alt="Litematica Block Filter icon">
</p>

<h1 align="center">Litematica Block Filter</h1>

<p align="center">
  Hide block types in your Litematica schematics, or swap them for other blocks, without leaving the game.
</p>

<p align="center">
  <a href="https://github.com/Scrongler/litematica-block-filter/actions/workflows/build.yml"><img src="https://github.com/Scrongler/litematica-block-filter/actions/workflows/build.yml/badge.svg" alt="Build status"></a>
  <a href="https://github.com/Scrongler/litematica-block-filter/releases/latest"><img src="https://img.shields.io/github/v/release/Scrongler/litematica-block-filter" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Scrongler/litematica-block-filter" alt="MIT license"></a>
</p>

This is a small client-side Fabric add-on for [Litematica](https://modrinth.com/mod/litematica). Press a hotkey and a panel opens next to your schematic, with one tab for filtering blocks and one for replacing them.

![The Filter tab next to a schematic of a house](images/filter.png)

## Filter blocks

Every block type in your placed schematics gets a switch. Turn one off and those blocks disappear from the schematic right away, while the panel is still open. That makes it easy to look inside a build, or to work on one material at a time.

![The same house with its roof and walls hidden, showing the inside](images/filter-hidden.png)

- **Easy place skips hidden blocks.** It only places what you can see.
- Search by name or ID, or use **Show all** and **Hide all**.
- Your choice is saved and applies to all schematics.
- Hiding a block only changes what you see. The schematic itself stays the same.

## Replace blocks

The **Replace** tab lists every block type with its amount, like a material list. Click **Replace**, pick any block in Minecraft, and every block of that type is swapped.

| Pick the new block | Done |
| --- | --- |
| ![The block picker with a search for deepslate](images/picker.png) | ![The house with deepslate walls](images/replaced.png) |

- The material list and easy place use the new block.
- Shared properties are kept, so stairs still face the same way.
- **Undo** takes back one swap at a time until you close the panel.

> [!IMPORTANT]
> Swaps are lost when you close the game unless you save them. Click **Save schematic** to open Litematica's save screen. Hold Shift while saving to overwrite the original file.

A swap changes all placed schematics, not just the selected one.

## Install

You need:

| | Version |
| --- | --- |
| Minecraft | 26.3 |
| [Fabric Loader](https://fabricmc.net/use/) | 0.19.5 or newer |
| [Litematica](https://modrinth.com/mod/litematica) | 0.29.3 or newer 0.29.x |
| [MaLiLib](https://modrinth.com/mod/malilib) | 0.30.3 or newer 0.30.x |

1. Download the `.jar` from the [latest release](https://github.com/Scrongler/litematica-block-filter/releases/latest).
2. Put it in your `mods` folder, together with Litematica and MaLiLib.

It runs on the client only, so the server doesn't need it. Fabric API isn't required.

## Use

1. Load and place a schematic with Litematica.
2. Press <kbd>M</kbd> + <kbd>B</kbd> to open the panel.

To change the hotkey, click the **Key** button at the bottom of the Filter tab. Settings are stored in `config/litematica-block-filter.json`.

### Known issue

If you turn on Litematica's `easyPlacePostRewrite` option, placing blocks by hand can be blocked even with easy place off. This comes from how Litematica handles the key. The option is off by default.

## Build from source

You need JDK 25.

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. On Linux and macOS, run `chmod +x gradlew` first if you get a permission error. The jar ends up in `build/libs/`.

## Bugs and ideas

[Open an issue](https://github.com/Scrongler/litematica-block-filter/issues) and include your Minecraft, Litematica and MaLiLib versions, plus the log if the game crashed.

## License

[MIT](LICENSE). Litematica and MaLiLib are separate projects by masa and sakura-ryoko. This add-on isn't affiliated with them and contains none of their code.
