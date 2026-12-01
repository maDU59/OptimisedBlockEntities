package fr.madu59.obe.client.compat.netherchested;

import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.registry.Registry;
import fuzs.netherchested.common.client.renderer.blockentity.NetherChestRenderer;
import fuzs.netherchested.common.init.ModRegistry;

public class NetherChestedCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", ModRegistry.NETHER_CHEST_BLOCK_ENTITY_TYPE.value());
        RegistryApi.registerMaterialProvider(ModRegistry.NETHER_CHEST_BLOCK_ENTITY_TYPE.value(), (state) -> NetherChestRenderer.NETHER_CHEST_TEXTURE.withPrefix("entity/chest/"));
        RegistryApi.registerModelLayerLocationProvider(ModRegistry.NETHER_CHEST_BLOCK_ENTITY_TYPE.value(), (state) -> NetherChestRenderer.NETHER_CHEST_MODEL_LAYER_LOCATION);

        System.out.println("--- Nether Chested Compat ---");
        System.out.println(Registry.getGroup(ModRegistry.NETHER_CHEST_BLOCK_ENTITY_TYPE.value()));
        System.out.println(Registry.getGroup(ModRegistry.NETHER_CHEST_BLOCK.value().defaultBlockState()));
    }
}
