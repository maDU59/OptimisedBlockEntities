## Core Features
* **Block Entity Meshing:** Converts supported block entities into chunk meshes *(toggleable per block entity type)*.
* **Smooth Lighting & Ambient Occlusion:** Applies proper smooth lighting and AO to meshed block entities *(toggleable per block entity type)*.
* **Non meshable Block Entity Support:** Includes optimizations for block entities that cannot be meshed by skipping their rendering early when they are empty *(toggleable per block entity type)*.
* **Sign Text Backface Culling:** Culls the backfaces of sign text when not visible *(toggleable in config)*.
* **Closed Shulker Box Face Culling:** Applies block-state face culling to closed shulker boxes *(toggleable in config)*.
* **Cullface Generation:** Automatically culls hidden faces on meshed block entities *(toggleable in config)*.
* **Model Optimization:** Strips unseen internal geometry from meshed models, such as the inside faces of chests *(toggleable in config)*.
* **Custom Render Distance for Non-Meshed Block Entities:** Configurable render distance cap for remaining standard block entities *(toggleable in config)*.
* **Extended Render Distance:** Meshed block entities remain visible at any distance as long as their chunk is rendered.
* **Hybrid Animation System:** Preserves animations by routing block entities through the standard block entity renderer while moving, and back to the meshing path when static.
* **In-Game Configuration:** Fully customizable via OBE's built-in config screen or directly inside Sodium's settings menu.
* **Blacklist System:** Both user-configurable and developer-configurable blacklists to exclude problematic modded block entities if visual issues occur.
* **Developer API:** Allows other mod authors to add meshing support or opt their block entities out of meshing.
* **100% Client-Side:** Only needs to be installed on the client; works seamlessly on vanilla and modded servers.
* **No Dependencies:** Runs standalone without requiring any external library mods.
* **Fixes:** Fixes MC-309997

---

## Meshable Block Entities
* **Chests**
* **Trapped Chests**
* **Ender Chests**
* **Copper Chests**
* **Shulker Boxes**
* **Signs** *(Minecraft 26.1.2 and older; no longer needed in 26.2+)*
* **Hanging Signs** *(Minecraft 26.1.2 and older; no longer needed in 26.2+)*
* **Beds** *(Minecraft 26.1.2 and older; no longer needed in 26.2+)*
* **Copper Golems**
* **Banners** *(pole only, so the flag keeps its animation)*
* **Decorated Pots**
* **Bells**
* **Lecterns**
* **Skull Blocks** *(only skulls using textures from game files; custom player skin textures remain unmeshed)*

## Meshable Static Entities
* **Cushions**

## Block Entities Skipping the Block Entity Renderer When Empty
* **Signs**
* **Hanging Signs**
* **Brushable Blocks**
* **Shelves**
* **Spawners**
* **Vaults**
* **Campfires**
* **Beacons**

---

## Mod & Pipeline Compatibility
* **Rendering Pipelines:** Compatible with Vanilla, Indigo (FRAPI), Sodium, Embeddium, Iris, Oculus, Nvidium, VulkanMod, Vanillin, and more. In case of incompatibility, it disables the features causing issues and keeps the rest of the mod functional.
* **Optimization Mods:** Works alongside Lithium, Phosphor, ImmediatelyFast, C2ME, FerriteCore, BetterBeds and other popular performance mods.
* **Entity Culling Integration:** Includes dedicated optimizations when running alongside Entity Culling.
* **Iris Shader Shadows:** Meshed block entities cast shadows (even on low shader presets) at virtually zero extra performance cost when using Iris.
* **LOD Support:** Meshed block entities render inside Distant Horizons and Voxy LODs.
* **Custom Models & Textures:** Compatible with EMF / ETF and resource packs that rely on them.
* **Modded Block Entities:** Includes built-in optimizations for many modded block entities *(see `README.md` for the full list)*, as well as nearly all modded wooden signs and hanging signs that use vanilla's sign renderer.
