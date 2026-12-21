## Optimized Block Entities (OBE)

OBE is a fully client side mod that significantly improves the rendering speed of block entities but not just that!

You won't lose animations, this mod keeps the animations of animated block entities likes chest and shulker boxes, it also supports **EMF** and **ETF**, which means it is compatible with **FA: Objects**!

You should also check out [Better Block Entities](https://modrinth.com/mod/better-block-entities), it was the first mod to optimize block entities on 1.21+ and did that very well. Both mods do not work in the same way, but he gave me some inspiration and 1 or 2 clever tricks.

## How it works

This mod renders supported block entities just like any other block, this means they are meshed into the terrain and rendering terrain is much faster than rendering entities so it gives a **HUGE** performances boost. To keep animations, they are only rendered through the terrain when they are static, otherwise it goes through the vanilla renderer.

## Features

- Improved FPS: Huge performance boost that scales with the number of block entities visible without increasing chunk meshing times.
- Better lighting on block entities: they now support smooth lighting and ambient occlusion.
- Extended render distance: block entities can be seen from a lot further away.
- Config: Every feature, block entity optimization or visual improvement can be toggled inside OBE's config screen (accessible through `/obeConfig` or mod menu) or Sodium's config screen.
- Improved LODs: Distant Horizons and Voxy will render block entities more accurately.
- Customizable non-meshed render distance: Set your own render distance for non-meshed block entities, overriding Vanilla's 64 blocks default.

## Performances

<table>
  <caption>FPS: 470 OBE / 370 BBE / 50 Sodium only</caption>
  <tr><td><img alt = "OBE: 470FPS" src = "https://cdn.modrinth.com/data/cached_images/30b811bc5db78c13923a98e63a3b16e9b39b12c4.jpeg"></td>
  <td><img alt = "BBE: 370FPS" src = "https://cdn.modrinth.com/data/cached_images/a0a001c555688ce69373d2fdf365f0f1d87e0f11.jpeg"></td>
  <td><img alt = "Sodium only: 50FPS" src = "https://cdn.modrinth.com/data/cached_images/cabeb3af7c6baeaa3f9073d675c6881ab75dd7d5.jpeg"></td></tr>
</table>

<sub>*Performance tests ran on Minecraft 26.1.2 with OBE 1.2.6, BBE 1.3.6 and Sodium 0.9.2 in FHD on a RTX 5060 laptop, an AMD Ryzen 7 260 w and 16Go of DDR5 RAM. 18000 chests.*</sub>

## Why

Mods like this already exists like:
- [BBE](https://modrinth.com/mod/better-block-entities), but it requires Sodium to run, isn't available on Neoforge (at least not at the time of OBE development) and heavily modifies Minecraft's block entity rendering pipeling
- [EBE](https://modrinth.com/mod/ebe), but it is sadly not updated anymore and isn't available on Neoforge

Both are awesome, the developers did great work but I wanted to make one that:
- Is updated and available on most modern Minecraft versions
- Is less intrusive, which means better compatibility with other mods and not being tied to a single Sodium version
- Is available on Neoforge as well as Fabric
- Includes a way to support modded block entities

## List of all optimized block entities

<details>
<summary>Optimized block entities</summary>
<ul>
<li>Chests</li>
<li>Shulker boxes</li>
<li>Signs</li>
<li>Decorated pots</li>
<li>Skulls (with no custom texture¹)</li>
<li>Beds</li>
<li>Copper golems</li>
<li>Bells</li>
<li>Banners (only the wooden post, not the flag as that would prevent the animation)</li>
<li>Lecterns</li>
<li>Beacons</li>
<li>Campfires</li>
<li>Shelves</li>
<li>Brushable blocks</li>
<li>Spawners</li>
<li>Vaults</li>
</ul>

<sub>¹: Some skulls with custom textures from Hypixel's Skyblock can also be optimized by using [this resource pack](https://modrinth.com/resourcepack/obe-x-hypixel-skyblock)</sub>

</details>

## Modded block entities optimizations

OBE also optimizes block entities from the following mods:
- [Quark](https://modrinth.com/mod/quark)
- [Lootr](https://modrinth.com/mod/lootr)
- [Carved Wood](https://modrinth.com/mod/carved-wood)
- [Iron chests](https://modrinth.com/mod/iron-chests)
- [More Chest variants](https://modrinth.com/mod/more-chest-variants-lieonlion)
- Mods using [Blueprint](https://modrinth.com/mod/blueprint) (Woodworks and more)
- Mods using [BCLIB](https://modrinth.com/mod/bclib) (BetterEnd and BetterNether)
- [Every Compat](https://modrinth.com/mod/every-compat)
- [Pipez](https://modrinth.com/mod/pipez)
- [Framed Blocks](https://modrinth.com/mod/framedblocks)
- [The Twilight Forest](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest)
- [Vanilla Backport](https://modrinth.com/mod/vanillabackport)
- [Oh The Biomes We've Gone](https://modrinth.com/mod/oh-the-biomes-weve-gone)
- [Biomes O' Plenty](https://modrinth.com/mod/biomes-o-plenty)
- [Ecologics](https://modrinth.com/mod/ecologics)
- [Nether Chested](https://modrinth.com/mod/nether-chested)
- [Echo Chest](https://modrinth.com/mod/echo-chest)

As well as nearly every modded (hanging) sign that is a texture variant of the vanilla signs.

## Trouble shooting

Invisible or duplicate block entities:

> OBE works out of the box with all major rendering pipelines, including Vanilla, Indigo, Sodium, Embeddium, Nvidium, and VulkanMod.
If you use an unsupported renderer (such as OptiFine or OptiFabric), OBE automatically disables incompatible optimizations in most cases to prevent visual bugs.<br>If you still notice invisible or duplicate block entities, open OBE's config screen and toggle off the specific block entity optimization causing the issue.

## Modpacks

Feel free to include this mod in any of your modpacks, telling me would be nice but is not mandatory.