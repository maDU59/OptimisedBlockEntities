package fr.madu59.obe.client.util.blockentity;

import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;

public class DecoratedPotUtil {
    public static Object getModelKey(Object be){
        if(be instanceof DecoratedPotBlockEntity decoratedPotBlockEntity) {
            DecoratedPotBlockEntity.Decorations decorations = decoratedPotBlockEntity.getDecorations();
            if(decorations.equals(DecoratedPotBlockEntity.Decorations.EMPTY)) decorations = null;
            return decorations;
        }
        return null;
    }
}
