package fr.madu59.obe.client.util.model;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.object.cushion.CushionModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.config.SettingsManager;

public class ModelUtil {
    public static boolean isCull(RenderType renderType, BlockState blockState, Model<?> model) {
        boolean isCull = renderType.name.contains("_cull") && !renderType.name.contains("_no_cull");

        if (SettingsManager.MODEL_OPTIMIZATION.getValue()) {
            Block block = blockState.getBlock();
            if(block instanceof ShulkerBoxBlock) isCull = true;
            else if(block instanceof DecoratedPotBlock) isCull = true;
            else if(block instanceof BellBlock) isCull = true;
            else if(block instanceof LecternBlock) isCull = true;
            else if(block instanceof BannerBlock) isCull = true;
            else if(block instanceof BedBlock) isCull = true;
            else if(block instanceof StandingSignBlock || block instanceof WallSignBlock) isCull = true;
            else if(block instanceof CopperGolemStatueBlock) isCull = true;
            else if(model instanceof CushionModel) isCull = true;
        }
        return isCull;
    }

    public static boolean isEmissive(RenderType renderType) {
        return renderType.name.contains("eyes") || renderType.name.contains("emissive");
    }
}
