package fr.madu59.obe.client.compat.bclib;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;

import fr.madu59.obe.client.api.registry.RegistryApi;
import fr.madu59.obe.client.util.Backports;

import org.betterx.bclib.registry.BaseBlockEntities;

public class BclibCompat {
    
    public static void init() {

        RegistryApi.registerBlockEntityType("chest", BaseBlockEntities.CHEST);

        RegistryApi.registerMaterialProvider(BaseBlockEntities.CHEST, (state) -> {
            ChestType type = Backports.getValueOrElse(state, ChestBlock.TYPE, ChestType.SINGLE);

            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());

            String texturePath = blockId.getPath();

            if(type == ChestType.LEFT) texturePath += "_left";
            else if(type == ChestType.RIGHT) texturePath += "_right";
            return ResourceLocation.tryBuild(blockId.getNamespace(), "entity/chest/" + texturePath);
        });
    }
}
