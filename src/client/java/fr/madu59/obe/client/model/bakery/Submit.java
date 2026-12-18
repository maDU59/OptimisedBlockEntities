package fr.madu59.obe.client.model.bakery;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import com.mojang.blaze3d.vertex.PoseStack;

public record Submit(Model model, RenderType renderType, UvMapping uvMapping, PoseStack.Pose pose){}
