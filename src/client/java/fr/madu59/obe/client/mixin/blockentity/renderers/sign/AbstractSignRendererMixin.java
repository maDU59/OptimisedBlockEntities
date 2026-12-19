package fr.madu59.obe.client.mixin.blockentity.renderers.sign;

import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;

import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityRenderStateExt;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;

@Mixin(AbstractSignRenderer.class)
public abstract class AbstractSignRendererMixin<S extends SignRenderState> {

    @Shadow
    public abstract void submitSignText(SignRenderState signRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, boolean bl);

    @Shadow
    public abstract void translateSignText(PoseStack poseStack, boolean bl, Vec3 vec3);

    @Shadow
    public abstract Vec3 getTextOffset();

    @Shadow
    public abstract void translateSign(PoseStack poseStack, float f, BlockState blockState);

    @Inject(method = "submitSignText", at = @At("HEAD"), cancellable = true)
    public void obe$cancelSignText(SignRenderState signRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, boolean bl, CallbackInfo ci){
        poseStack.pushPose();
        this.translateSignText(poseStack, bl, this.getTextOffset());
        if(SettingsManager.SIGN_TEXT_CULLING.getValue() && (ModCompat.isShadowPass() || !obe$isFacingCamera(poseStack))) {
            ci.cancel();
        }
        poseStack.popPose();
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    public void obe$cancelExtract(CallbackInfo ci, @Local S state, @Local SignBlockEntity be){
        ((BlockEntityRenderStateExt)state).obe$isBaked(RenderModeManager.isBaked(be));
    }

    @Inject(method = "submitSignWithText", at = @At("HEAD"), cancellable = true)
    public void obe$cancelSubmit(SignRenderState signRenderState, PoseStack poseStack, BlockState blockState, SignBlock signBlock, WoodType woodType, Model.Simple simple, ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay, SubmitNodeCollector submitNodeCollector, CallbackInfo ci){
        if(((BlockEntityRenderStateExt)signRenderState).obe$isBaked()){
            ci.cancel();

            poseStack.pushPose();
            this.translateSign(poseStack, -signBlock.getYRotationDegrees(blockState), blockState);
            // this.submitSign(poseStack, signRenderState.lightCoords, woodType, simple, crumblingOverlay, submitNodeCollector);
            this.submitSignText(signRenderState, poseStack, submitNodeCollector, true);
            this.submitSignText(signRenderState, poseStack, submitNodeCollector, false);
            poseStack.popPose();
        }
    }

    @Unique
    private static boolean obe$isFacingCamera(PoseStack poseStack) {
        PoseStack.Pose topPose = poseStack.last();
        Matrix4f pose = topPose.pose();
        Matrix3f normal = topPose.normal();
        return Math.fma(normal.m20(), pose.m30(), Math.fma(normal.m21(), pose.m31(), normal.m22() * pose.m32())) < 0.0f;
    }
}
