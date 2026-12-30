package fr.madu59.obe.client.model.bakery;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public record Submit(Model model, RenderType renderType, TextureAtlasSprite texture, PoseStack poseStack, Material.Baked particle, BlockState blockState, boolean ambientOcclusion, BlockEntity blockEntity, boolean isCull, boolean isEmissive){}
