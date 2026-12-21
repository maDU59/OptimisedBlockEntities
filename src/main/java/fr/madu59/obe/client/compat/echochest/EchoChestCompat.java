package fr.madu59.obe.client.compat.echochest;

import fr.madu59.obe.client.api.registry.RegistryApi;

import fuzs.echochest.EchoChest;
import fuzs.echochest.init.ModRegistry;

public class EchoChestCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", ModRegistry.ECHO_CHEST_BLOCK_ENTITY_TYPE.get());
        RegistryApi.registerMaterialProvider(ModRegistry.ECHO_CHEST_BLOCK_ENTITY_TYPE.get(), (state) -> EchoChest.id("entity/chest/echo"));
    }
}
