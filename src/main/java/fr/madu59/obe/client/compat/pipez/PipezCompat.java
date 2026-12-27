package fr.madu59.obe.client.compat.pipez;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.client.api.registry.RegistryApi;

import de.maxhenkel.pipez.blocks.tileentity.ModTileEntities;
import de.maxhenkel.pipez.blocks.tileentity.PipeTileEntity;

public class PipezCompat {
    public static void init() {
        RegistryApi.registerGroup("pipez_pipes");
        RegistryApi.registerBlockEntityType("pipez_pipes", ModTileEntities.ITEM_PIPE.get(), ModTileEntities.FLUID_PIPE.get(), ModTileEntities.GAS_PIPE.get(), ModTileEntities.UNIVERSAL_PIPE.get(), ModTileEntities.ENERGY_PIPE.get());
        RegistryApi.registerModelKey(PipezCompat::getCacheKey, ModTileEntities.ITEM_PIPE.get(), ModTileEntities.FLUID_PIPE.get(), ModTileEntities.GAS_PIPE.get(), ModTileEntities.UNIVERSAL_PIPE.get(), ModTileEntities.ENERGY_PIPE.get());
    }

    public static Object getCacheKey(BlockEntity entity){
        if(entity instanceof PipeTileEntity pipeBe){
            int key = 0;
            for (Direction side : Direction.values()) {
                key += pipeBe.isExtracting(side) ? 1 << side.ordinal() : 0;
            }
            return key;
        }
        else{
            return null;
        }
    }
}