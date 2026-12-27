package fr.madu59.obe.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.multiplayer.ClientLevel;

import org.spongepowered.asm.mixin.Mixin;

import fr.madu59.obe.client.model.bakery.ModelBaker;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @WrapMethod(method = "setLevel")
    public void obe$setLevel(ClientLevel clientLevel, ReceivingLevelScreen.Reason reason, Operation<Void> original) {
        original.call(clientLevel, reason);
        ModelBaker.bakeSimpleModels();
    }
}
