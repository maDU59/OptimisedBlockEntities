package fr.madu59.obe.client.compat.morechestvariants;

import fr.madu59.obe.client.api.registry.RegistryApi;

import dev.lieonlion.mcv.init.FabricMoreChestVariantsBlocks;

public class MoreChestVariantsCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", FabricMoreChestVariantsBlocks.MORE_CHEST_BLOCK_ENTITY, FabricMoreChestVariantsBlocks.MORE_TRAPPED_CHEST_BLOCK_ENTITY);
    }
}
