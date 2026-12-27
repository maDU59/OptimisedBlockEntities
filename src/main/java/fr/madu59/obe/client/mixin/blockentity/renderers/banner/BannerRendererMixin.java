package fr.madu59.obe.client.mixin.blockentity.renderers.banner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import fr.madu59.obe.client.model.bakery.ModelBaker;
import fr.madu59.obe.client.renderer.misc.RenderModeManager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(BannerRenderer.class)
public abstract class BannerRendererMixin {

    @Shadow
    public ModelPart flag;

    @Shadow
    public ModelPart pole;

    @Shadow
    public ModelPart bar;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void obe$cancelSubmit(BannerBlockEntity bannerBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, CallbackInfo ci){
        if(RenderModeManager.isBaked(bannerBlockEntity)) {
            ci.cancel();

            float g = 0.6666667F;
            boolean bl = bannerBlockEntity.getLevel() == null;
            poseStack.pushPose();
            long l;
            if (bl) {
                l = 0L;
                poseStack.translate(0.5F, 0.5F, 0.5F);
                this.pole.visible = true;
            } else {
                l = bannerBlockEntity.getLevel().getGameTime();
                BlockState blockState = bannerBlockEntity.getBlockState();
                if (blockState.getBlock() instanceof BannerBlock) {
                    poseStack.translate(0.5F, 0.5F, 0.5F);
                    float h = -RotationSegment.convertToDegrees((Integer)blockState.getValue(BannerBlock.ROTATION));
                    poseStack.mulPose(Axis.YP.rotationDegrees(h));
                    this.pole.visible = true;
                } else {
                    poseStack.translate(0.5F, -0.16666667F, 0.5F);
                    float h = -(blockState.getValue(WallBannerBlock.FACING)).toYRot();
                    poseStack.mulPose(Axis.YP.rotationDegrees(h));
                    poseStack.translate(0.0F, -0.3125F, -0.4375F);
                    this.pole.visible = false;
                }
            }

            poseStack.pushPose();
            poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
            // VertexConsumer vertexConsumer = ModelBakery.BANNER_BASE.buffer(multiBufferSource, RenderType::entitySolid);
            // this.pole.render(poseStack, vertexConsumer, i, j);
            // this.bar.render(poseStack, vertexConsumer, i, j);
            BlockPos blockPos = bannerBlockEntity.getBlockPos();
            float k = ((float)Math.floorMod((long)(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13) + l, 100L) + f) / 100.0F;
            this.flag.xRot = (-0.0125F + 0.01F * Mth.cos(((float)Math.PI * 2F) * k)) * (float)Math.PI;
            this.flag.y = -32.0F;
            BannerRenderer.renderPatterns(poseStack, multiBufferSource, i, j, this.flag, ModelBakery.BANNER_BASE, true, bannerBlockEntity.getBaseColor(), bannerBlockEntity.getPatterns());
            poseStack.popPose();
            poseStack.popPose();
        }
    }

    @WrapMethod(method = "renderPatterns(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/resources/model/Material;ZLnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/level/block/entity/BannerPatternLayers;Z)V")
    private static void obe$renderPatterns(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, ModelPart modelPart, Material material, boolean bl, DyeColor dyeColor, BannerPatternLayers bannerPatternLayers, boolean bl2, Operation<Void> original) {
        if(!ModelBaker.isBaking()) original.call(poseStack, multiBufferSource, i, j, modelPart, material, bl, dyeColor, bannerPatternLayers, bl2);
    }
}
