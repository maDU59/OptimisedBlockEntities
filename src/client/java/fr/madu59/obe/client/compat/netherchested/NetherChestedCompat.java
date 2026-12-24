package fr.madu59.obe.client.compat.netherchested;

import fr.madu59.obe.client.api.registry.RegistryApi;

import fuzs.netherchested.common.init.ModRegistry;

public class NetherChestedCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", ModRegistry.NETHER_CHEST_BLOCK_ENTITY_TYPE.value());
    }
}
