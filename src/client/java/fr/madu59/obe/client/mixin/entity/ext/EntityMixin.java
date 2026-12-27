package fr.madu59.obe.client.mixin.entity.ext;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager.RenderMode;

@Mixin(Entity.class)
public abstract class EntityMixin implements EntityExt {
    @Unique private RenderMode renderMode = RenderMode.ENTITY;
    @Unique private RenderMode renderModeDelayed = RenderMode.TERRAIN;
    @Unique private boolean isSupported = false;
    @Unique private boolean hasSpecialRenderer = false;
    @Unique private long timerStart = 0;
    @Unique private int timerDuration = 0;
    @Unique private boolean isEnabled = true;
    @Unique private boolean forceEntity = false;
    @Unique private boolean canFailBake = false;

    @Override public boolean obe$isSupported() { return isSupported; }
    @Override public void obe$isSupported(boolean bl) {this.isSupported = bl; }

    @Override public RenderMode obe$renderMode() { return renderMode; }
    @Override public void obe$renderMode(RenderMode mode) {
        if(isEnabled) renderMode = mode;
        renderModeDelayed = mode;
    }

    @Override public RenderMode obe$renderModeDelayed() { return renderModeDelayed; }
    @Override public void obe$renderModeDelayed(RenderMode mode) { renderModeDelayed = mode; }

    @Override public boolean obe$hasSpecialRenderer() { return hasSpecialRenderer; }
    @Override public void obe$hasSpecialRenderer(boolean bl) { hasSpecialRenderer = bl; }

    @Override public boolean obe$isEnabled() { return isEnabled; }
    @Override public void obe$isEnabled(boolean bl) {
        isEnabled = bl;
        if(!isEnabled) renderMode = RenderMode.ENTITY;
    }

    @Override public boolean obe$isTimerFinished(){
        if(timerStart == 0) return false;
        else return Minecraft.getInstance().level.getGameTime() - timerStart > timerDuration;
    }

    @Override public void obe$setTimer(long start, int duration){
        timerStart = start;
        timerDuration = duration;
    }

    @Override public boolean obe$forceEntity() { return forceEntity; }
    @Override public void obe$forceEntity(boolean bl) { forceEntity = bl; }

    @Override public boolean obe$canFailBake() { return canFailBake; }
    @Override public void obe$canFailBake(boolean bl) { canFailBake = bl; }
}