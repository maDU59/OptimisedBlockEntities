package fr.madu59.obe.client.model.bakery;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;

public record Submit(Model model, RenderType renderType, TextureAtlasSprite texture, PoseStack.Pose pose, Material.Baked particle, BlockState blockState){}
