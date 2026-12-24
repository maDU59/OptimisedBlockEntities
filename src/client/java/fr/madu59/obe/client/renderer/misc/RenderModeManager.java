package fr.madu59.obe.client.renderer.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.OBE;
import fr.madu59.obe.client.api.blockentity.BlockEntityAPI;
import fr.madu59.obe.client.api.rendering.MeshingPredicatesAPI;
import fr.madu59.obe.client.chunk.ChunkTaskHolder;
import fr.madu59.obe.client.config.Option;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityRenderStateExt;
import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.renderer.entity.ext.EntityRenderStateExt;
import fr.madu59.obe.client.resources.ResourceUtil;

public class RenderModeManager {

    public static void setRenderMode(BlockEntity be, RenderMode mode, BlockPos pos){
        setRenderMode((BlockEntityExt)be, mode, pos);
    }

    public static void setRenderMode(BlockEntityExt ext, RenderMode mode, BlockPos pos){
        if(ext.obe$renderMode() != mode) {
            setDirty(pos);
            ext.obe$renderMode(mode);
            ext.obe$renderModeDelayed(mode);
        }
    }

    public static boolean shouldRenderEntity(EntityRenderState state){
        return shouldRenderEntity(((EntityRenderStateExt)state).entity());
    }

    public static <T extends Entity> boolean shouldRenderEntity(T entity){
        return shouldRenderEntity((EntityExt)entity);
    }

    public static <T extends Entity> boolean shouldRenderEntity(EntityExt ext){
        return !isBaked(ext);
    }

    public static <T extends BlockEntity> boolean shouldRenderEntity(BlockEntityExt ext){
        return !isBaked(ext) || ext.obe$renderBoth();
    }

    public static boolean isBaked(BlockEntityRenderState state){
        return isBaked(((BlockEntityRenderStateExt)state).blockEntity());
    }

    public static <T extends BlockEntity> boolean isBaked(T be){
        return isBaked((BlockEntityExt)be);
    }

    public static <T extends Entity> boolean isBaked(EntityExt ext){
        return ext.obe$isEnabled() && ext.obe$renderMode() == RenderMode.TERRAIN && !ext.obe$forceEntity() && ext.obe$isSupported();
    }

    public static <T extends BlockEntity> void setRenderModeDelayed(T be, RenderMode mode, BlockPos pos){
        setRenderModeDelayed((BlockEntityExt)be, mode, pos);
    }

    public static void setRenderModeDelayed(BlockEntityExt ext, RenderMode mode, BlockPos pos){
        if(ext.obe$renderModeDelayed() != mode && (mode != RenderMode.TERRAIN || canBeTerrain(ext))){
            ext.obe$renderModeDelayed(mode);
            if(!ext.obe$isDummy()){
                if(mode == RenderMode.TERRAIN){
                    BlockEntityAPI.updateModel((BlockEntity) (Object) ext);
                }
                setDirty(pos);
            }
        }
    }

    public static void setDirty(BlockPos pos){
        Minecraft client = Minecraft.getInstance();
        if(client.level == null) return;
        if (!client.isSameThread()) {
            client.execute(() -> setDirty(pos));
            return;
        }
        client.levelExtractor.blockChanged(pos, 8);
    }

    public static void updateBlockEntityOnChunkRemesh(BlockEntityExt ext, SectionPos pos){
        if(!ext.obe$isSupported()) return;
        else if(!SettingsManager.MOD_TOGGLE.getValue()) ext.obe$isEnabled(false);
        else{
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

    public static boolean canBeTerrain(BlockEntityExt ext){
        Level level = Minecraft.getInstance().level;
        if(level == null) return false;

        BlockEntity be = (BlockEntity)ext;
        BlockState state = level.getBlockState(be.getBlockPos());

        try {
            return ResourceUtil.getModel(state) != null;
        }
        catch(Exception e){
            OBE.LOGGER.warn("Exception while checking if block entity can be rendered as terrain: ", e);
            return false;
        }
    }

    public static enum RenderMode {
        TERRAIN,
        ENTITY
    }
}
