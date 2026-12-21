package fr.madu59.obe.client.util.blockentity;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.config.SettingsManager;

public class ShulkerBoxUtil {
    public static ResourceLocation getMaterial(BlockState state){
        if(state.getBlock() instanceof ShulkerBoxBlock block){
            DyeColor color = block.getColor();
            if (color == null) {
                return Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION.texture();
            } else {
                if(color.getId() >= 0 && color.getId() < Sheets.SHULKER_TEXTURE_LOCATION.size()){
                    return Sheets.SHULKER_TEXTURE_LOCATION.get(color.getId()).texture();
                }
            }
        }
        
        return null;
    }

    public static ModelLayerLocation getModelLayerLocation(BlockState state){
        return ModelLayers.SHULKER_BOX;
    }

    public static void transform(BlockState state, PoseStack poseStack){
        Direction facing = state.getValue(ShulkerBoxBlock.FACING);
        poseStack.translate(0.5F, 0.5F, 0.5F);
        float scale = 1.001f;
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(facing.getRotation());
        poseStack.scale(1.0F, -1.0F, -1.0F);
        poseStack.translate(0.0F, -1.0F, 0.0F);
    }

    public static ModelLayerLocation getModelLayerLocation(BlockState state, BlockEntity be){
        return getModelLayerLocation(state);
    }

    public static void transform(BlockState state, BlockEntity be, PoseStack poseStack){
        transform(state, poseStack);
    }
}
