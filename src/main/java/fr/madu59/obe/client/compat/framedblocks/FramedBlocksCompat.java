package fr.madu59.obe.client.compat.framedblocks;

import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.client.api.registry.RegistryApi;

import xfacthd.framedblocks.api.camo.CamoContainer;
import xfacthd.framedblocks.api.camo.empty.EmptyCamoContainer;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.blockentity.special.FramedChestBlockEntity;

public class FramedBlocksCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", FBContent.BE_TYPE_FRAMED_CHEST.get());
        RegistryApi.registerModelKey(FramedBlocksCompat::getModelKey, FBContent.BE_TYPE_FRAMED_CHEST.get());
    }

    public static Object getModelKey(BlockEntity be){
        if(be instanceof FramedChestBlockEntity fbe){
            CamoContainer<?, ?> camo = fbe.getCamo();
            if(camo == null || camo == EmptyCamoContainer.EMPTY) return null;
            return camo.getContent();
        }
        return null;
    }
}
