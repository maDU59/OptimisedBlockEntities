## Optimized Block Entities (OBE)

OBE is a fully client side mod that significantly improves the rendering speed of block entities but not just that!

You won't lose animations, this mod keeps the animations of animated block entities likes chest and shulker boxes, it also supports **EMF** and **ETF**, which means it is compatible with **FA: Objects**!

You should also check out [Better Block Entities](https://modrinth.com/mod/better-block-entities), it was the first mod to optimize block entities on 1.21+ and did that very well. Both mods do not work in the same way, but he gave me some inspiration and 1 or 2 clever tricks.

## How it works

This mod renders supported block entities just like any other block, this means they are meshed into the terrain and rendering terrain is much faster than rendering entities so it gives a **HUGE** performances boost. To keep animations, they are only rendered through the terrain when they are static, otherwise it goes through the vanilla renderer.

## Features

- Improved FPS : Huge performance boost that scales with the number of block entities visible.
- Better lighting on block entities : they now support smooth lighting and ambient occlusion.
- Better render distance : block entities can be seen from a lot further away
- Config : Every block entity optimization can be toggled, same for the ambient occlusion.
- Improved LODs: LODs from Distant Horizons and Voxy will render block entities more accurately.

## Performances

<table>
  <caption>FPS: 760 OBE / 520 BBE / 30 Sodium only</caption>
  <tr><td><img alt = "OBE: 760FPS" src = "https://cdn.modrinth.com/data/cached_images/6a8cc4f821534d1fa6acae0d24c4626db12fbc3e.png"></td>
  <td><img alt = "BBE: 520FPS" src = "https://cdn.modrinth.com/data/cached_images/16b9fa3f8a2de7cc2f588c624f04c20816f0ce90.png"></td>
  <td><img alt = "Sodium only: 30FPS" src = "https://cdn.modrinth.com/data/cached_images/1ccae3753f9912e1fecbdf26d9990bd986c19000.png"></td></tr>
</table>

<sub>*Performance tests ran on Minecraft 26.1.2 with OBE 1.1.27 and BBE 1.3.5 with Sodium 0.9.0 in FHD on a RTX 5060 laptop, an AMD Ryzen 7 260 w and 16Go of DDR5 RAM*</sub>

## Why

Mods like this already exists like:
- [BBE](https://modrinth.com/mod/better-block-entities), but it requires Sodium to run, isn't available on Neoforge (at least not at the time of OBE development) and heavily modifies Minecraft's block entity rendering pipeling
- [EBE](https://modrinth.com/mod/ebe), but it is sadly not updated anymore and isn't available on Neoforge

Both are awesome, the developers did great work but I wanted to make one that:
- Is updated and available on most modern Minecraft versions
- Is less intrusive, which means better compatibility with other mods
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
<li>Beacons</li>
<li>Lecterns</li>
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

## Trouble shooting

Invisible or duplicate block entities:

> Only vanilla, Indigo, Sodium (embeddium on forge 1.20.1), Nvidium and VulkanMod rendering pipelines are fully supported, issues may happen with other ones like Optifine, Embeddium, Optifabric etc... in that case it is recommended to disable the OBE optimizations causing the issues using OBE's config screen.

## Modpacks

Feel free to include this mod in any of your modpacks, telling me would be nice but is not mandatory.