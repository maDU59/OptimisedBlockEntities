package fr.madu59.obe.client.util.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.Cushion;

public class CushionUtil{
    public record CacheKey(double relativeX, double relativeY, double relativeZ, float yRot, int colorId){
        public CacheKey(Entity entity){
            double relativeX = 0;
            double relativeY = 0;
            double relativeZ = 0;
            int color = 0;
            if(entity instanceof Cushion cushion) {
                relativeX = cushion.getX() - cushion.getPos().getX();
                relativeY = cushion.getY() - cushion.getPos().getY();
                relativeZ = cushion.getZ() - cushion.getPos().getZ();
                color = cushion.getColor().getId();
            }
            this(relativeX, relativeY, relativeZ, entity.getRotationVector().y, color);
        }
    }
}