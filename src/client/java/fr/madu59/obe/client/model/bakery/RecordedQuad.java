package fr.madu59.obe.client.model.bakery;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.geometry.BakedQuad;

public record RecordedQuad(BakedQuad bakedQuad, PoseStack.Pose pose){}