package fr.madu59.obe.client.compat.emf;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.model.bakery.Submit;

import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.models.parts.EMFModelPart;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.utils.EMFEntity;

public class EMFCompat {

    // Thanks to Traben, EMF/ETF dev for helping fixing issues with the compatibility  :D
    
    public static void applyRestPose(ModelPart root, Submit submit) {
        if (submit != null && root instanceof EMFModelPart emfPart) {
            root = emfPart.getRoot();
            if(submit.blockEntity() != null) {
                applyRestPose(root, submit.blockEntity());
            }
            else if(submit.blockState() != null && submit.blockState().getBlock() instanceof EntityBlock entityBlock) {
                applyRestPose(root, entityBlock.newBlockEntity(BlockPos.ZERO, submit.blockState()));
            }
        }
    }

    public static <T extends BlockEntity> void applyRestPose(ModelPart root, BlockEntity be) {
        try{
            if (root instanceof EMFModelPartRoot emfRoot) {
                EMFAnimationApi.animateModelForEntity((EMFEntity) be, emfRoot, true);
            }
        }
        catch(Exception e){
            OBE.LOGGER.error("Error occurred while applying rest pose to EMF modelPart", e);
        }
    }
}
