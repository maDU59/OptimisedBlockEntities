package fr.madu59.obe.client.renderer.blockentity;

import java.util.function.Function;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;
import fr.madu59.obe.client.resources.ResourceUtil;

import org.jetbrains.annotations.Nullable;

public class BlockEntityModelsManager {

    public BlockEntityModelsManager(){}

    public @Nullable BlockStateModel getModel(BlockState state, BlockPos pos, BlockStateModel originalModel, BlockAndTintGetter level){
        if (!state.hasBlockEntity()) return null;
        return getModel(state, originalModel, level.getBlockEntity(pos));
    }

    public @Nullable BlockStateModel getModel(BlockState state, BlockStateModel originalModel, BlockEntity be){

        if (be == null) return null;

        BlockEntityExt ext = (BlockEntityExt)be;
        if (!ext.obe$isSupported() || !ext.obe$hasSpecialRenderer() || !ext.obe$isEnabled()) return null;

        if(ext.obe$renderModeDelayed() == RenderMode.TERRAIN){
            Function<BlockEntity, Object> key = ModelKeyRegistry.getKey(be.getType());
            if(key != null){
                BlockStateModel model = ResourceUtil.getModel(state, key.apply(be));
                if(model != null) return model;
            }

            return originalModel;
        }

        return originalModel;
    }

    public static boolean getAmbientOcclusion(String group){
        if (group == null) return false;
        return switch (group) {
            case "chest" -> SettingsManager.CHEST_AMBIENT_OCCLUSION.getValue();
            case "banner" -> SettingsManager.BANNER_AMBIENT_OCCLUSION.getValue();
            case "skull" -> SettingsManager.SKULL_AMBIENT_OCCLUSION.getValue();
            case "bell" -> SettingsManager.BELL_AMBIENT_OCCLUSION.getValue();
            case "decorated_pot" -> SettingsManager.DECORATED_POT_AMBIENT_OCCLUSION.getValue();
            case "copper_golem_statue" -> SettingsManager.COPPER_GOLEM_AMBIENT_OCCLUSION.getValue();
            case "shulker_box" -> SettingsManager.SHULKER_BOX_AMBIENT_OCCLUSION.getValue();
            case "sign" -> SettingsManager.SIGN_AMBIENT_OCCLUSION.getValue();
            case "hanging_sign" -> SettingsManager.SIGN_AMBIENT_OCCLUSION.getValue();
            case "bed" -> SettingsManager.BED_AMBIENT_OCCLUSION.getValue();
            case "lectern" -> SettingsManager.LECTERN_AMBIENT_OCCLUSION.getValue();
            default -> false;
        };
    }

    public @Nullable BlockStateModel fail(BlockEntity be){
        ((BlockEntityExt) be).obe$hasSpecialRenderer(false);
        ((BlockEntityExt) be).obe$renderModeDelayed(RenderMode.ENTITY);
        return null;
    }
}
