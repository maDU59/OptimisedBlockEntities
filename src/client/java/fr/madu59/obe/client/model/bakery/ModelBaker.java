package fr.madu59.obe.client.model.bakery;

import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.OBEClient;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.CompositeBlockStateModel;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.BlockEntityModelsManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.resources.ResourceUtil;

public class ModelBaker {
    private static final MyOwnCollector collector = new MyOwnCollector();
    private static final WeakHashMap<BlockEntity, Boolean> specialBlockEntities = new WeakHashMap<>();
    private static BlockState bakedBlockState;
    private static boolean IS_BAKING = false;

    public static void registerSpecialBlockEntity(BlockEntity be){
        specialBlockEntities.put(be, false);
    }

    public static void updateModel(BlockEntityExt ext, Consumer<BlockEntity> onUpdate){
        if(ext.obe$hasSpecialRenderer()){
            BlockEntity be = (BlockEntity)ext;
            BlockState state = be.getBlockState();
            if(Minecraft.getInstance().level != null && !Minecraft.getInstance().level.getBlockState(be.getBlockPos()).isAir()) state = Minecraft.getInstance().level.getBlockState(be.getBlockPos());
            ModelBaker.bakeSpecialModel(be, state, onUpdate);
        }
    }

    public static <E extends BlockEntity, S extends BlockEntityRenderState> BlockStateModel bakeSpecialModel(E be, BlockState state, Consumer<BlockEntity> onUpdate) {
        Function<BlockEntity, Object> keyFunction = ModelKeyRegistry.getKey(be.getType());
        if(keyFunction == null) return null;

        Object key = keyFunction.apply(be);

        BlockEntityExt ext = (BlockEntityExt) be;

        if (key == null) {
            BlockStateModel simple = ResourceUtil.getModel(state);
            ext.obe$forceEntity(simple == null);
            return null;
        }

        BlockStateModel model = ResourceUtil.getModel(state, key);

        if (model != null) {
            ext.obe$forceEntity(false);
            return model;
        }

        model = bakeModel(be, state);

        if(model == null) return null;

        ResourceUtil.cache(state, key, model);
        if(onUpdate != null) onUpdate.accept(be);
        return model;
    }

    public static <E extends BlockEntity, S extends BlockEntityRenderState> BlockStateModel bakeModel(E be, BlockState state) {
        try {
            if (((BlockEntityExt)be).obe$noRecording()) return ResourceUtil.getDefaultModel(state);

            BlockEntityRenderer<E, S> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);

            if (renderer == null) return null;

            beginBake(state);

            S renderState = renderer.createRenderState();
            renderer.extractRenderState(be, renderState, 0, Vec3.atCenterOf(be.getBlockPos()), null);

            collector.setBlockState(state);
            collector.setParticleMaterial(ResourceUtil.getDefaultModel(state).particleMaterial());
            collector.setAmbientOcclusion(BlockEntityModelsManager.getAmbientOcclusion(Registry.getGroup(be.getType())));
            collector.setBlockEntity(be);
            renderer.submit(renderState, new PoseStack(), collector, new CameraRenderState());

            BlockStateModel res = null;
            for (BlockStateModel model : collector.getModels()) {
                if (model != null) {
                    res = new CompositeBlockStateModel(res, model);
                }
            }

            if (res == null) return ResourceUtil.getDefaultModel(state);

            if (state.getRenderShape() == RenderShape.MODEL) res = new CompositeBlockStateModel(res, ResourceUtil.getDefaultModel(state));

            ((BlockEntityExt)be).obe$forceEntity(false);

            return res;
        } catch (Throwable e) {
            if(SettingsManager.DEBUG.getValue()) OBE.LOGGER.error("Error while baking model for block entity " + be.getType(), e);
            ((BlockEntityExt)be).obe$forceEntity(true);
            return null;
        } finally {
            endBake();
            collector.clear();
        }
    }

    public static <E extends Entity, S extends EntityRenderState> BlockStateModel bakeEntityModel(E entity, Function<E, Object> keyFunction) {
        if(keyFunction == null) return null;

        Object key = keyFunction.apply(entity);

        BlockStateModel model = ResourceUtil.getEntityModel(key);
        if(model != null) return model;

        model = bakeEntityModel(entity);

        if(model == null) return null;

        ResourceUtil.cache(key, model);
        return model;
    }

    public static <E extends Entity, S extends EntityRenderState> BlockStateModel bakeEntityModel(E entity) {
        try {
            EntityRenderer<E, S> renderer = (EntityRenderer<E, S>) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);

            if (renderer == null) return null;

            beginBake(null);

            S renderState = renderer.createRenderState();
            renderer.extractRenderState(entity, renderState, 0);

            if(entity instanceof Cushion){
                collector.setAmbientOcclusion(SettingsManager.CUSHION_AMBIENT_OCCLUSION.getValue());
            }
            collector.setEntity(entity);
            renderer.submit(renderState, new PoseStack(), collector, new CameraRenderState());

            BlockStateModel res = null;
            for (BlockStateModel model : collector.getModels()) {
                if (model != null) {
                    res = new CompositeBlockStateModel(res, model);
                }
            }

            if (res == null) return OBEClient.EMPTY_BAKED_MODEL;

            ((EntityExt)entity).obe$forceEntity(false);

            return res;
        } catch (Throwable e) {
            if(SettingsManager.DEBUG.getValue()) OBE.LOGGER.error("Error while baking model for entity " + entity.getType(), e);
            ((EntityExt)entity).obe$forceEntity(true);
            return null;
        } finally {
            endBake();
            collector.clear();
        }
    }

    public static void bakeModels(){
        bakeSimpleModels();
        bakeSpecialModels();
    }

    public static void bakeSimpleModels(){
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof EntityBlock eb)) continue;
            if (Registry.getBlockEntityType(block.defaultBlockState()) == null) continue;
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                BlockEntity be = eb.newBlockEntity(BlockPos.ZERO, state);
                if (be == null || Registry.getGroup(be.getType()) == null) continue;
                ((BlockEntityExt)be).obe$isDummy(true);
                be.setLevel(Minecraft.getInstance().level);
                BlockStateModel model = ModelBaker.bakeModel(be, state);
                if(model != null) ResourceUtil.cache(state, model);
            }
        }
    }

    public static void bakeSpecialModels(){
        for(BlockEntity be : specialBlockEntities.keySet()){
            if(be == null) continue;
            BlockState state = be.getBlockState();
            if(Minecraft.getInstance().level != null && !Minecraft.getInstance().level.getBlockState(be.getBlockPos()).isAir()) state = Minecraft.getInstance().level.getBlockState(be.getBlockPos());
            ModelBaker.bakeSpecialModel(be, state, null);
        }
    }

    public static void beginBake(BlockState state){
        bakedBlockState = state;
        IS_BAKING = true;
    }

    public static void endBake(){
        IS_BAKING = false;
    }

    public static boolean isBaking(){
        return IS_BAKING;
    }

    public static BlockState getBakedBlockState(){
        return bakedBlockState;
    }
}
