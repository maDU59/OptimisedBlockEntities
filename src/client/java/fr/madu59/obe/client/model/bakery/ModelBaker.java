package fr.madu59.obe.client.model.bakery;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.model.CompositeBlockStateModel;
import fr.madu59.obe.client.registry.ModelKeyRegistry;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.BlockEntityModelsManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.resources.ResourceUtil;

public class ModelBaker {
    private static final RecordingBufferSource recordingBufferSource = new RecordingBufferSource();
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

    public static <E extends BlockEntity> BlockStateModel bakeSpecialModel(E be, BlockState state, Consumer<BlockEntity> onUpdate) {
        Function<BlockEntity, Object> keyFunction = ModelKeyRegistry.getKey(be.getType());
        if(keyFunction == null) return null;

        Object key = keyFunction.apply(be);

        BlockStateModel model;
        if(key == null) model = ResourceUtil.getModel(state);
        else model = ResourceUtil.getModel(state, key);

        if(model != null) return model;

        model = bakeModel(be, state);

        if(model == null) return null;

        ResourceUtil.cache(state, key, model);
        if(onUpdate != null) onUpdate.accept(be);
        return model;
    }

    public static <E extends BlockEntity> BlockStateModel bakeModel(E be, BlockState state) {
        try {
            BlockEntityRenderer<E> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);

            if (renderer == null) return null;

            beginBake(state);

            collector.setBlockState(state);
            collector.setParticleMaterial(ResourceUtil.getDefaultModel(state).particleIcon());
            collector.setAmbientOcclusion(BlockEntityModelsManager.getAmbientOcclusion(Registry.getGroup(be.getType())));
            collector.setBlockEntity(be);

            Level level = be.getLevel();
            int light;
            if (level != null) {
                light = LevelRenderer.getLightColor(level, be.getBlockPos());
            } else {
                light = 15728880;
            }

            renderer.render(be, 0f, new PoseStack(), recordingBufferSource, light, OverlayTexture.NO_OVERLAY, Vec3.ZERO);
            List<BlockStateModel> models = new ArrayList<>();
            for (Submit submit : collector.getSubmits()) {
                if (submit != null) models.add(new BlockEntityStateModel(submit));
            }

            if (models.isEmpty()) return ResourceUtil.getDefaultModel(state);

            BlockStateModel res = models.getFirst();
            for (int i = 1; i < models.size(); i++) {
                res = new CompositeBlockStateModel(res, models.get(i));
            }

            if (state.getRenderShape() == RenderShape.MODEL) res = new CompositeBlockStateModel(res, ResourceUtil.getDefaultModel(state));

            ((BlockEntityExt)be).obe$forceEntity(false);

            return res;
        } catch (Exception e) {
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

            int light = renderer.getPackedLightCoords(entity, 0);

            collector.setEntity(entity);
            renderer.render(renderState, new PoseStack(), recordingBufferSource, light);
            List<BlockStateModel> models = new ArrayList<>();
            for (Submit submit : collector.getSubmits()) {
                if (submit != null) models.add(new BlockEntityStateModel(submit));
            }

            BlockStateModel res = models.getFirst();
            for (int i = 1; i < models.size(); i++) {
                res = new CompositeBlockStateModel(res, models.get(i));
            }

            ((EntityExt)entity).obe$forceEntity(false);

            return res;
        } catch (Exception e) {
            OBE.LOGGER.error("ERROR", e);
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
                ((BlockEntityExt)be).obe$isDummy(true);
                be.setLevel(Minecraft.getInstance().level);
                if (be == null || Registry.getGroup(be.getType()) == null) continue;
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

    public static MyOwnCollector getCollector(){
        return collector;
    }
}
