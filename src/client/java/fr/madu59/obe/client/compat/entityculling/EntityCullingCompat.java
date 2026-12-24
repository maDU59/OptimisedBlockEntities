package fr.madu59.obe.client.compat.entityculling;

import net.minecraft.client.Minecraft;

import fr.madu59.obe.client.renderer.blockentity.SpecialBlockEntityRenderingManager;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import dev.tr7zw.entityculling.EntityCullingModBase;

public class EntityCullingCompat {
    public static void init() {
        Minecraft.getInstance().submit(() -> EntityCullingModBase.instance.addDynamicBlockEntityWhitelist(
                (be) -> RenderModeManager.isBaked(be) || SpecialBlockEntityRenderingManager.shouldSkipRendering(be)
            )
        );
    }
}
