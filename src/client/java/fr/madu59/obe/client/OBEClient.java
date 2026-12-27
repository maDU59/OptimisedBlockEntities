package fr.madu59.obe.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;

import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.configscreen.OptimisedBlockEntitiesConfigScreen;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.platform.PlatformHelper;
import fr.madu59.obe.client.registry.Registry;
import fr.madu59.obe.client.resources.loader.SkullPackLoader;

public class OBEClient implements ClientModInitializer {

	public static final BlockEntityStateModel EMPTY_BAKED_MODEL = new BlockEntityStateModel();

	@Override
	public void onInitializeClient() {
		Registry.init();
		ModCompat.init();
		OptimisedBlockEntitiesConfigScreen.registerCommand();
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SkullPackLoader());
		PlatformHelper.registerPlatformEvents();
	}
}