package fr.madu59.obe.client.compat.lootr;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.client.api.registry.RegistryApi;

import noobanidus.mods.lootr.common.api.LootrRegistry;
import noobanidus.mods.lootr.common.block.entity.LootrChestBlockEntity;
import noobanidus.mods.lootr.common.block.entity.LootrShulkerBoxBlockEntity;

public class LootrCompat {
    public static void init(){
        RegistryApi.registerBlockEntityType("chest", LootrRegistry.getChestBlockEntity(), LootrRegistry.getTrappedChestBlockEntity());
        RegistryApi.registerModelKey(LootrCompat::getChestCacheKey, LootrRegistry.getChestBlockEntity(), LootrRegistry.getTrappedChestBlockEntity());

        RegistryApi.registerBlockEntityType("shulker_box", LootrRegistry.getShulkerBoxBlockEntity());
        RegistryApi.registerModelKey(LootrCompat::getShulkerBoxCacheKey, LootrRegistry.getShulkerBoxBlockEntity());
    }

    public static Object getChestCacheKey(BlockEntity be) {
        return be instanceof LootrChestBlockEntity lootrChestBe && Minecraft.getInstance().player != null && lootrChestBe.hasClientOpened(Minecraft.getInstance().player);
    }

    public static Object getShulkerBoxCacheKey(BlockEntity be) {
        return be instanceof LootrShulkerBoxBlockEntity lootrShulkerBoxBe && Minecraft.getInstance().player != null && lootrShulkerBoxBe.hasClientOpened(Minecraft.getInstance().player);
    }
}
