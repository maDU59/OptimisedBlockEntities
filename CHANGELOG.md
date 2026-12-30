# What's new:
2.0.0 is a major update introducing a new way of baking the block entities.
There's no performance improvement, however it is now much more compatible with other mods including:
- Content mods (it's far easier to add support for modded block entities)
- Mods that modify the rendering of vanilla block entities (e.g. [Ender Christmas Plus](https://modrinth.com/mod/ender-christmas-plus))

## Beta 2:
- Improved performance of Decorated Pots
- Fixed skeleton and wither skeleton skulls z-fighting

## Beta 3:
- Bug fixes
- Improvements to the baking speed
- Added existing optimizations for modded block entities back

## Beta 4:
- Improved compatibility with modded block entities relying on `level.getBlockState(BlockPos)`

## Beta 5:
- Added back EMF compatibility
- Improved performance of Shulker Boxes

## Beta 6:
- Minor changes to make it easier to backport to older versions of Minecraft

## Beta 7:
- Minor bug fixes

## Beta 8:
- Performance improvements
- Bug fixes
- Compatibility improvements

## Beta 9:
- Allow for tinted quads on 1.21.10 and older
- Fixed invisible block entities when the baking failed
- Bug fixes and performance improvements when not using Sodium or VulkanMod

## Beta 10:
- Allow for emissive quads
- Optimization

## TODO before the stable release:
- Fix potential bugs