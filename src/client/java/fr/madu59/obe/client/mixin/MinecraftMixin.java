package fr.madu59.obe.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.resources.ResourceUtil;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @WrapMethod(method = "setLevel")
    public void obe$setLevel(ClientLevel level, Operation<Void> original) {
        original.call(level);
        ResourceUtil.clearCache();
        ModelBaker.bakeSimpleModels();
    }
}
