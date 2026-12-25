package fr.madu59.obe.client.renderer.entity;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import fr.madu59.obe.client.chunk.ChunkTaskHolder;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;
import fr.madu59.obe.client.util.entity.CushionUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class MeshableEntityTracker {
    private static final Map<SectionPos, Map<Integer, MeshableEntityData>> meshableEntities = new ConcurrentHashMap<>();

    public static void registerMeshableEntity(Entity entity, BlockPos pos) {
        if(!entity.level().isClientSide() || !((EntityExt)entity).obe$isSupported()) return;

        int id = 0;
        try{
            id = entity.getId();
        }
        catch(Exception e){
            return;
        }

        MeshableEntityData data = null;
        SectionPos sectionPos = SectionPos.of(pos);

        if(entity.getType() == EntityTypes.CUSHION && entity instanceof Cushion cushion){
            data = new CushionSnapshot(entity.level(), id, sectionPos, cushion.getPos(), cushion.position(), cushion.getRotationVector(), cushion.getColor());
        }

        if(data == null) return;
        getSectionMap(sectionPos).put(id, data);
        ((EntityExt)entity).obe$renderModeDelayed(RenderMode.TERRAIN);
        RenderModeManager.setDirty(pos);
    }

    public static void deregisterMeshableEntity(Entity entity, BlockPos pos) {
        if(!entity.level().isClientSide() || !((EntityExt)entity).obe$isSupported()) return;

        int id = 0;
        try{
            id = entity.getId();
        }
        catch(Exception e){
            return;
        }

        getSectionMap(pos).remove(id);
        ChunkTaskHolder.addTask(SectionPos.of(pos), () -> ((EntityExt)entity).obe$renderMode(RenderMode.ENTITY));
        RenderModeManager.setDirty(pos);
    }

    public static void deleteInvalidMeshableEntity(int id, BlockPos pos) {
        getSectionMap(pos).remove(id);
    }

    public static void updateMeshableEntity(Entity entity, BlockPos pos) {
        if(!entity.level().isClientSide() || !((EntityExt)entity).obe$isSupported()) return;
        if(entity.isRemoved()) deregisterMeshableEntity(entity, pos);
        else registerMeshableEntity(entity, pos);
    }

    public static Collection<MeshableEntityData> getMeshableEntities(SectionPos pos) {
        Map<Integer, MeshableEntityData> map = meshableEntities.get(pos);
        if(map == null) return null;
        else return map.values();
    }

    private static Map<Integer, MeshableEntityData> getSectionMap(BlockPos pos){
        return getSectionMap(SectionPos.of(pos));
    }

    private static Map<Integer, MeshableEntityData> getSectionMap(SectionPos pos){
        return meshableEntities.computeIfAbsent(pos, k -> new ConcurrentHashMap<>());
    }

    public static void clearData(){
        meshableEntities.clear();
    }

    public abstract class MeshableEntityData {
        private final int id;
        private final BlockPos blockPos;
        private final Vec3 pos;
        private final SectionPos sectionPos;
        private final Level level;
        protected BlockEntityStateModel model;

        protected MeshableEntityData(int id, BlockPos blockPos, Vec3 pos, SectionPos sectionPos, Level level) {
            this.id = id;
            this.blockPos = blockPos;
            this.pos = pos;
            this.sectionPos = sectionPos;
            this.level = level;
        }

        public int id(){
            return id;

        }
        public BlockPos blockPos(){
            return blockPos;
        }

        public Vec3 pos(){
            return pos;
        }

        public SectionPos sectionPos(){
            return sectionPos;
        }

        public Level level(){
            return level;
        }

        public abstract boolean isEnabled();

        public BlockEntityStateModel getModel(){
            return model;
        }

        public abstract void updateModel();
    }

    public final class CushionSnapshot extends MeshableEntityData{
        private final Vec2 rotation;
        private final DyeColor color;

        public CushionSnapshot(Level level, int id, SectionPos sectionPos, BlockPos blockPos, Vec3 pos, Vec2 rotation, DyeColor color) {
            super(id, blockPos, pos, sectionPos, level);
            this.rotation = rotation;
            this.color = color;
            updateModel();
        }

        public Vec2 rotation(){
            return rotation;
        }

        public DyeColor color(){
            return color;
        }

        @Override
        public boolean isEnabled(){
            return SettingsManager.OPTIMISED_CUSHIONS.getValue();
        }

        @Override
        public void updateModel(){
            this.model = CushionUtil.getModel(this);
        }
    }
}
