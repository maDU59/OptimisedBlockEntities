package fr.madu59.obe.client.model.bakery;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;

import fr.madu59.obe.client.OBEClient;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.model.CompositeBlockStateModel;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.resources.ResourceUtil;

public class ModelBaker<E extends BlockEntity, S extends BlockEntityRenderState> {
    private final MyOwnCollector collector = new MyOwnCollector();

    public BlockStateModel bakeModel(BlockEntityExt ext) {
        E be = (E)(BlockEntity)(Object)ext;
        BlockState state = be.getBlockState();
        Level level = Minecraft.getInstance().level;
        if(level != null){
            state = level.getBlockState(be.getBlockPos());
        }

        BlockEntityRenderer<E, S> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(be);

        if(renderer == null) return OBEClient.EMPTY_BAKED_MODEL;

        S renderState = renderer.createRenderState();
        renderer.extractRenderState(be, renderState, 0, Vec3.atCenterOf(be.getBlockPos()), null);

        collector.init();
        collector.setBlockState(state);
        collector.setParticleMaterial(ResourceUtil.getDefaultModel(state).particleMaterial());
        renderer.submit(renderState, new PoseStack(), collector, new CameraRenderState());
        List<BlockStateModel> models = new ArrayList<>();
        for(Submit submit: collector.getSubmits()){
            if(submit != null) models.add(new BlockEntityStateModel(submit));
        }

        if(models.isEmpty()) return OBEClient.EMPTY_BAKED_MODEL;

        BlockStateModel res = models.getFirst();
        for(int i = 1; i < models.size(); i++){
            res = new CompositeBlockStateModel(res, models.get(i));
        }

        return res;
    }
}
