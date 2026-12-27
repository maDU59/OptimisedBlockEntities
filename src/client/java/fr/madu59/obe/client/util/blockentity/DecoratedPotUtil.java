package fr.madu59.obe.client.util.blockentity;

import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;

public class DecoratedPotUtil {
    public static Object getModelKey(Object be){
        if(be instanceof DecoratedPotBlockEntity decoratedPotBlockEntity) {
            PotDecorations decorations = decoratedPotBlockEntity.getDecorations();
            if(decorations.equals(PotDecorations.EMPTY)) decorations = null;
            return decorations;
        }
        return null;
    }
}
