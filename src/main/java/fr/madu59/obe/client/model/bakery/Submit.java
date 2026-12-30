package fr.madu59.obe.client.model.bakery;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public record Submit(ModelPart modelPart, RenderType renderType, TextureAtlasSprite texture, PoseStack poseStack, TextureAtlasSprite particle, BlockState blockState, boolean ambientOcclusion, BlockEntity blockEntity, int tint, boolean isCull, boolean isEmissive){}
