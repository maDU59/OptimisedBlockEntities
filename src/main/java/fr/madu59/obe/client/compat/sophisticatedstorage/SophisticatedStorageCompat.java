package fr.madu59.obe.client.compat.sophisticatedstorage;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.WoodType;

import fr.madu59.obe.client.api.registry.RegistryApi;

import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderInfo;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.ShulkerBoxBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.block.StorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;

public class SophisticatedStorageCompat {
    public static void init() {
        RegistryApi.registerBlockEntityType("chest", ModBlocks.CHEST_BLOCK_ENTITY_TYPE.get());
        RegistryApi.registerBlockEntityType("shulker_box", ModBlocks.SHULKER_BOX_BLOCK_ENTITY_TYPE.get());

        RegistryApi.registerModelKey(SophisticatedStorageCompat::getModelKey, ModBlocks.CHEST_BLOCK_ENTITY_TYPE.get());
        RegistryApi.registerModelKey(SophisticatedStorageCompat::getModelKey, ModBlocks.SHULKER_BOX_BLOCK_ENTITY_TYPE.get());
    }

    public static Object getModelKey(BlockEntity blockEntity) {
        int mainColor = -1;
        int accentColor = -1;
        WoodType woodType = null;
        boolean shouldShowLock = false;
        boolean shouldShowTier = false;
        boolean shouldShowUpgrades = false;
        boolean isPacked = false;
        boolean isMainChest = false;
        RenderInfo.DisplayItem displayItem = null;
        if(blockEntity instanceof ChestBlockEntity chestBlockEntity) {
            StorageWrapper storageWrapper = chestBlockEntity.getMainStorageWrapper();
            mainColor = storageWrapper.getMainColor();
            accentColor = storageWrapper.getAccentColor();
            woodType = chestBlockEntity.getWoodType().orElse(null);
            shouldShowLock = chestBlockEntity.shouldShowLock();
            shouldShowTier = chestBlockEntity.shouldShowTier();
            shouldShowUpgrades = chestBlockEntity.shouldShowUpgrades();
            isPacked = chestBlockEntity.isPacked();
            isMainChest = chestBlockEntity.isMainChest();
            displayItem = storageWrapper.getRenderInfo().getItemDisplayRenderInfo().getDisplayItem().orElse(null);
        }
        else if(blockEntity instanceof ShulkerBoxBlockEntity shulkerBoxBlockEntity) {
            mainColor = shulkerBoxBlockEntity.getStorageWrapper().getMainColor();
            accentColor = shulkerBoxBlockEntity.getStorageWrapper().getAccentColor();
            shouldShowLock = shulkerBoxBlockEntity.shouldShowLock();
            shouldShowTier = shulkerBoxBlockEntity.shouldShowTier();
            shouldShowUpgrades = shulkerBoxBlockEntity.shouldShowUpgrades();
            displayItem = shulkerBoxBlockEntity.getStorageWrapper().getRenderInfo().getItemDisplayRenderInfo().getDisplayItem().orElse(null);
        }
        return new SophisticatedStorageModelKey(mainColor, accentColor, woodType, shouldShowLock, shouldShowTier, shouldShowUpgrades, isPacked, isMainChest, displayItem);
    }

    public record SophisticatedStorageModelKey(int mainColor, int accentColor, WoodType woodType, boolean shouldShowLock, boolean shouldShowTier, boolean shouldShowUpgrades, boolean isPacked, boolean isMainChest, RenderInfo.DisplayItem displayItem) {}
}
