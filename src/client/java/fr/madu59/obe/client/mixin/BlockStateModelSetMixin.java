package fr.madu59.obe.client.mixin;

import java.util.Map;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import fr.madu59.obe.OBE;
import fr.madu59.obe.client.OBEClient;
import fr.madu59.obe.client.model.CompositeBlockStateModel;
import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import fr.madu59.obe.client.config.Option;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.BlockEntityModelsManager;
import fr.madu59.obe.client.resources.ResourceUtil;

import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BlockStateModelSet.class)
public abstract class BlockStateModelSetMixin {

    @Unique private final ModelBaker modelBaker = new ModelBaker();
    @Unique private final BlockEntityModelsManager blockEntityModelsManager = new BlockEntityModelsManager();
    @Unique private final Identifier missingTexture = Identifier.tryParse("minecraft:missingno");

    @Shadow
    public Map<BlockState, BlockStateModel> modelByState;

    @Shadow
    private BlockStateModel missingModel;

    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    public BlockStateModel obe$getBlockStateModel(BlockStateModel original, BlockState state){
        if (!state.hasBlockEntity() || !SettingsManager.MOD_TOGGLE.getValue()) return original;

        try{ // In case of another mod trying to access the block states before the entity model set is populated
            String group = Registry.getGroup(state);
            if(group == null) return original;

            Option<Boolean> toggle = SettingsManager.GROUP_TOGGLE_SETTINGS.get(group);
            if(toggle != null && !toggle.getValue()) return original;

            BlockStateModel model = ResourceUtil.getModel(state);
            if(model == null){
                if(state.getBlock() instanceof EntityBlock entityBlock){
                    BlockEntity be = entityBlock.newBlockEntity(BlockPos.ZERO, state);
                    if(be instanceof BlockEntityExt ext){
                        be.setLevel(Minecraft.getInstance().level);
                        model = modelBaker.bakeModel(ext);
                        if(original != null) model = new CompositeBlockStateModel(original, model);
                    }
                }
            }
            if(model != null) return model;
            return original;
        }
        catch(Exception e){
            OBE.LOGGER.error("ERROR", e);
            return original;
        }
    }
}
