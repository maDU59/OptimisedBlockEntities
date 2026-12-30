package fr.madu59.obe.client.renderer.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;
import fr.madu59.obe.client.api.rendering.MeshingPredicatesAPI;
import fr.madu59.obe.client.chunk.ChunkTaskHolder;
import fr.madu59.obe.client.config.Option;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.resources.ResourceUtil;

public class RenderModeManager {

    public static <T extends BlockEntity> boolean shouldRenderEntity(BlockEntityExt ext){
        return !isBaked(ext) || ext.obe$renderBoth();
    }

    public static <T extends BlockEntity> boolean isBaked(T be){
        return isBaked((BlockEntityExt)be);
    }

    public static <T extends BlockEntity> boolean isBaked(BlockEntityExt ext){
        return ext != null && !ModelBaker.isBaking() && ext.obe$isEnabled() && ext.obe$renderMode() == RenderMode.TERRAIN && !ext.obe$forceEntity() && ext.obe$isSupported();
    }

    public static <T extends BlockEntity> void setRenderModeDelayed(T be, RenderMode mode, BlockPos pos){
        setRenderModeDelayed((BlockEntityExt)be, mode, pos);
    }

    public static void setRenderModeDelayed(BlockEntityExt ext, RenderMode mode, BlockPos pos){
        if(ext.obe$renderModeDelayed() != mode){
            ext.obe$renderModeDelayed(mode);
            if(!ext.obe$isDummy()){
                if(mode == RenderMode.TERRAIN){
                    BlockEntityAPI.updateModel((BlockEntity)ext);
                }
                setDirty((BlockEntity)ext, pos);
            }
        }
    }

    public static void setDirty(BlockEntity be, BlockPos pos){
        Minecraft client = Minecraft.getInstance();
        if(client.level == null) return;
        if (!client.isSameThread()) {
            client.execute(() -> setDirty(be, pos));
            return;
        }
        BlockEntityExt ext = (BlockEntityExt)be;
        if(ext.obe$renderMode() == ext.obe$renderModeDelayed() && ext.obe$renderMode() == RenderMode.ENTITY) return;
        BlockState state = client.level.getBlockState(pos);
        client.levelRenderer.blockChanged(Minecraft.getInstance().level, pos, state, state, 8);
    }

    public static void setDirty(BlockPos pos){
        Minecraft client = Minecraft.getInstance();
        if(client.level == null) return;
        if (!client.isSameThread()) {
            client.execute(() -> setDirty(pos));
            return;
        }
        BlockState state = client.level.getBlockState(pos);
        client.levelRenderer.blockChanged(Minecraft.getInstance().level, pos, state, state, 8);
    }

    public static void updateBlockEntityOnChunkRemesh(BlockEntityExt ext, SectionPos pos, BlockState state){
        if(!ext.obe$isSupported()) return;
        else if(!SettingsManager.MOD_TOGGLE.getValue()) ext.obe$isEnabled(false);
        else{
            ext.obe$forceEntity(ResourceUtil.getModel(state, (BlockEntity)ext) == null);
            String group = Registry.getGroup(((BlockEntity)ext).getType());
            if(group == null) return;
            Option<Boolean> option = SettingsManager.GROUP_TOGGLE_SETTINGS.get(group);
            boolean isConfigEnabled = true;
            if(option != null) isConfigEnabled = option.getValue();

            ext.obe$isEnabled(isConfigEnabled && MeshingPredicatesAPI.shouldMesh((BlockEntity)ext));

            if(ext.obe$isEnabled()){
                if(ext.obe$isTimerFinished()){
                    ChunkTaskHolder.addTask(pos, () -> ext.obe$renderMode(RenderMode.TERRAIN));
                }
                if(ext.obe$renderMode() != ext.obe$renderModeDelayed()){
                    ChunkTaskHolder.addTask(pos, () -> ext.obe$renderMode(ext.obe$renderModeDelayed()));
                }
            }
        }
    }

    public static enum RenderMode {
        TERRAIN,
        ENTITY
    }
}
