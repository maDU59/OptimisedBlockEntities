package fr.madu59.obe.client.renderer.blockentity;

import java.util.function.Function;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;
import fr.madu59.obe.client.resources.ResourceUtil;

public class BlockEntityModelsManager {

    public BlockStateModel getModel(BlockState state, BlockStateModel originalModel, BlockEntity be){

        if (be == null) return originalModel;

        BlockEntityExt ext = (BlockEntityExt)be;
        if (!ext.obe$hasSpecialRenderer()) return originalModel;

        if(ext.obe$renderModeDelayed() == RenderMode.TERRAIN){
            Function<BlockEntity, Object> key = ModelKeyRegistry.getKey(be.getType());
            if(key != null){
                Object keyValue = key.apply(be);
                if(keyValue != null){
                    BlockStateModel model = ResourceUtil.getModel(state, keyValue);
                    if(model != null) return model;
                }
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
            case "pipez_pipes" -> true;
            default -> false;
        };
    }
}
