package fr.madu59.obe.client.compat.echochest;

import fr.madu59.obe.client.api.registry.RegistryApi;
import fuzs.echochest.common.client.renderer.blockentity.EchoChestRenderer;
import fuzs.echochest.common.init.ModRegistry;

public class EchoChestCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", ModRegistry.ECHO_CHEST_BLOCK_ENTITY_TYPE.value());
        RegistryApi.registerMaterialProvider(ModRegistry.ECHO_CHEST_BLOCK_ENTITY_TYPE.value(), (state) -> EchoChestRenderer.ECHO_CHEST_TEXTURE.withPrefix("entity/chest/"));
        RegistryApi.registerModelLayerLocationProvider(ModRegistry.ECHO_CHEST_BLOCK_ENTITY_TYPE.value(), (state) -> EchoChestRenderer.ECHO_CHEST_MODEL_LAYER_LOCATION);
    }
}
