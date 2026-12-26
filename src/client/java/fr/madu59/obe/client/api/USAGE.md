# API Usage

This API is provided for mod developers to make modded block entities compatible with OBE.

## How OBE works (what you need to know)

OBE bakes the geometry that a block entity's renderer would draw into the chunk mesh, so the block entity no longer has to be rendered every frame. To do that, OBE:

1. Looks at every block entity type registered in a **group** (`chest`, `shulker_box`, `skull`, ...).
2. For every block state of those types, creates a **dummy block entity** (position `0, 0, 0`, default data), runs its normal renderer (`extractRenderState` + `submit`) into a collector, and bakes the result into quads. This is the **default model** of that block state. Note that it doesn't bake text, only Models and ModelParts
3. If the look of a block entity depends on something that is *not* in its block state (decorated pot sherds, ...), you register a **model key**. OBE then bakes one model per distinct key value and uses it for every block entity with that key.

Things to keep in mind:

- All baking happens on the client main thread: when resources reload, when a world is joined, and when a block entity changes. Chunk-building threads only read finished models.
- If baking fails for a block entity (exception, missing texture, nothing submitted), OBE falls back to the normal block entity renderer for it. Nothing disappears.
- Models are shared between block entities with equal keys, so a key that is too precise wastes memory and a key that is too coarse shows the wrong model.
- Textures used by baked geometry must be stitched onto the block atlas, not standalone or separate atlas sheets—otherwise baking falls back to the normal renderer. To add your textures to the block atlas, see [here](../../../../../../../main/resources/assets/minecraft/atlases/blocks.json).

## Quick reference

| API                                                                                            | Purpose                                               |
|------------------------------------------------------------------------------------------------|-------------------------------------------------------|
| `RegistryApi.registerBlockEntityType(String group, BlockEntityType<?>... types)`               | Put block entity types in a group so OBE bakes them   |
| `RegistryApi.registerGroup(String id)`                                                         | Declare a new group                                   |
| `RegistryApi.registerModelKey(Function<BlockEntity, Object> key, BlockEntityType<?>... types)` | Give OBE the data your visuals depend on              |
| `RegistryApi.runWhenReady(Runnable)`                                                           | Run registrations once OBE's registry is initialised  |
| `BlockEntityAPI.updateModel(BlockEntity)` / `updateModel(BlockEntity, Consumer<BlockEntity>)`  | Ask OBE to recompute a block entity's model           |
| `MeshingPredicatesAPI.registerPredicate(Predicate<BlockEntity>)`                               | Stop OBE from meshing a block entity at certain times |

## Making your block entities compatible

Work out which of these you need:

| Your situation                                                            | Steps                        |
|---------------------------------------------------------------------------|------------------------------|
| Visuals depend only on the block state (e.g. one block per chest variant) | 1 + 2                        |
| Visuals also depend on block entity data                                  | 1 + 2 + 3                    |
| Visual updates are not always followed by a block state update            | 5                            |

### 1. Register the block entity type in a group

Registering a type in an existing group means it uses that group's behaviour and settings (for example the group's on/off option). The full list of built-in groups is in `assets/obe/registry.json` inside OBE's jar.

```java
RegistryApi.registerBlockEntityType("chest", MyBlockEntities.IRON_CHEST, MyBlockEntities.GOLD_CHEST)
```

Use `runWhenReady` if your mod may initialise before OBE: the code runs immediately when OBE is ready, or later when it becomes ready. A type belongs to one group, so register each type once.

**From JSON:** OBE reads a JSON file at startup, in this format:

```json
{
  "groups": {
    "chest": [
      "mymod:iron_chest",
      "mymod:gold_chest"
    ]
  }
}
```

Two files are read, in this order:

1. The built-in `assets/obe/registry.json` (inside OBE's jar).
2. The user's `config/obe/registry.json` (same format), for players and modpack makers.

Ids that don't resolve (for example a mod that is not installed) are skipped silently, and a type that is already in a group is ignored. The files are read once at startup, so changes need a restart. Mods can't add their own JSON file: use the API, or ask for your types to be added to the built-in file.

**A new group.** If your block entities don't fit an existing group, declare one with `RegistryApi.registerGroup("my_group")` (or just use a new group name in JSON) and register your types in it. New groups use OBE's generic baking and have no dedicated option in OBE's settings screen yet.

### 2. Make sure the textures are on the block atlas

OBE builds quads from sprites on the **block atlas**. If your block entity renderer uses a texture not in the block atlas, the bake fails and the block entity keeps its normal rendering.

Check OBE's own [`assets/minecraft/atlases/blocks.json`](src/main/resources/assets/minecraft/atlases/blocks.json): it already lists the vanilla entity texture folders and a few popular mods. If yours are not covered, you have two options:

1. Ship an atlas file like this in your mod:

   ```json
   {
     "sources": [
       { "type": "directory", "source": "entity/my_chest", "prefix": "entity/my_chest/" },
       { "type": "single", "resource": "mymod:special_texture" }
     ]
   }
   ```

   It must be at `assets/minecraft/atlases/blocks.json`, with `source` relative to `textures/` and without extensions. To avoid adding textures to the atlas for players who don't use OBE, put it in a built-in resource pack that is only enabled when OBE is present.

2. Ask for your texture directory to be added to OBE's `atlases/blocks.json`.

### 3. (Optional) Register a model key

You need a key when the block entity's look depends on data that is not in its block state.

```java
RegistryApi.registerModelKey(MyCompat::getChestKey, MyBlockEntities.IRON_CHEST);

public static Object getChestKey(BlockEntity be) {
    return be instanceof IronChestBlockEntity chest ? chest.getSkinId() : "default";
}
```

For more than one value, use a record:

```java
public record ChestKey(String skin, boolean glowing) {}

public static Object getChestKey(BlockEntity be) {
    return be instanceof MyChestBlockEntity chest ? new ChestKey(chest.getSkin(), chest.isGlowing()) : "default";
}
```

Rules for key functions:

- Return a value with proper `equals` and `hashCode`: a record, an enum, a `Boolean`, a `String`. If you return a collection, copy it and never modify it afterwards.
- Include everything that changes the geometry, texture or pose and is not in the block state. Leave out anything that doesn't (position, light, animation progress), or models won't be shared.
- Keep it fast, free of side effects and thread-safe. It is called often and not necessarily on the main thread. Don't let it throw.
- A block entity type has a single key function.
- If the key returns `null`, OBE will use the generic model. This may be useful for reducing RAM usage when the block entity is empty or has no special visuals.

OBE ships keys for decorated pots and skulls and uses the same API for its Lootr integration.

### 4. (Optional) Tell OBE when your data changed

OBE already recomputes a keyed block entity's model when it is added to the level, when its data is loaded, on `setChanged()` and when its block state changes. If your data changes some other way (for example a packet handler that sets a field without calling `setChanged()`), call this on the client main thread after changing it:

```java
BlockEntityAPI.updateModel(blockEntity);
```

There is an overload, `updateModel(blockEntity, onUpdate)`, whose `Consumer<BlockEntity>` is called after OBE has finished baking the new model if it has not been baked already.

### 5. (Optional) Stop OBE from meshing at certain times

If your block entity animates (a lid opening, a spinning part) or something else must draw it normally, register a predicate. It returns `true` when OBE may mesh the block entity and `false` when it must be rendered normally:

```java
MeshingPredicatesAPI.registerPredicate(be ->
    !(be instanceof MyChestBlockEntity chest) || !chest.isAnimating()
);
```

- Every registered predicate must return `true` for the block entity to be meshed.
- A predicate that throws is logged and ignored.
- Predicates are evaluated when a chunk section containing the block entity is built, which happens on chunk-building threads. Keep them fast, side-effect free and thread-safe.
- OBE only re-evaluates them when the section is rebuilt, so when your condition changes you must cause a chunk rebuild the way vanilla does for block changes.

## Troubleshooting

### Block entities show the wrong model, or share a model they shouldn't

Your model key is missing a value that affects the look. Add it to the key.

### The model doesn't update when my data changes

Make sure the data is part of the key, and call `BlockEntityAPI.updateModel(blockEntity)` when it changes without a normal update (step 4).

## Note

The API is provided on an "AS IS" and "AS AVAILABLE" basis.

The maintainer(s) of this API assume no responsibility or liability for any actions taken by developers using this API.
This API is not guaranteed to meet your specific requirements or expectation, to be uninterrupted, timely, secure, accurate, reliable, or completely error-free.

Any use of the API is strictly at the developer’s sole discretion and risk. Under no circumstances shall the maintainer(s) be liable for instances where the API is utilized to create, distribute, transmit, or render content that is illegal, offensive, or otherwise in violation of applicable domestic or international laws. Developers bear exclusive responsibility for ensuring that their use and integration of the API comply with all relevant legal frameworks, regulatory requirements, and third-party intellectual property rights.