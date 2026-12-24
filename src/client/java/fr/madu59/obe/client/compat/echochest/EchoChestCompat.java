package fr.madu59.obe.client.compat.echochest;

import fr.madu59.obe.client.api.registry.RegistryApi;

import fuzs.echochest.common.init.ModRegistry;

public class EchoChestCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", ModRegistry.ECHO_CHEST_BLOCK_ENTITY_TYPE.value());
    }
}
