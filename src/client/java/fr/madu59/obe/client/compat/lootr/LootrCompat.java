package fr.madu59.obe.client.compat.lootr;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;

import fr.madu59.obe.client.api.registry.RegistryApi;

import net.zestyblaze.lootr.block.entities.LootrChestBlockEntity;
import net.zestyblaze.lootr.block.entities.LootrShulkerBlockEntity;
import net.zestyblaze.lootr.init.ModBlockEntities;

public class LootrCompat {
    public static void init(){
        RegistryApi.registerBlockEntityType("chest", ModBlockEntities.SPECIAL_LOOT_CHEST, ModBlockEntities.SPECIAL_TRAPPED_LOOT_CHEST);
        RegistryApi.registerModelKey(LootrCompat::getChestCacheKey, ModBlockEntities.SPECIAL_LOOT_CHEST, ModBlockEntities.SPECIAL_TRAPPED_LOOT_CHEST);

        RegistryApi.registerBlockEntityType("shulker_box", ModBlockEntities.SPECIAL_LOOT_SHULKER);
        RegistryApi.registerModelKey(LootrCompat::getShulkerBoxCacheKey, ModBlockEntities.SPECIAL_LOOT_SHULKER);
    }

    public static Object getChestCacheKey(BlockEntity be) {
        return be instanceof LootrChestBlockEntity lootrChestBe && Minecraft.getInstance().player != null && lootrChestBe.getOpeners().contains(Minecraft.getInstance().player.getUUID());
    }

    public static Object getShulkerBoxCacheKey(BlockEntity be) {
        return be instanceof LootrShulkerBlockEntity lootrShulkerBoxBe && Minecraft.getInstance().player != null && lootrShulkerBoxBe.getOpeners().contains(Minecraft.getInstance().player.getUUID());
    }
}
