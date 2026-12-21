package fr.madu59.obe.client.util.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import fr.madu59.obe.client.OBEClient;
import fr.madu59.obe.client.util.Backports;

public class LecternUtil {
    public static ResourceLocation getMaterial(BlockState state){
        return EnchantTableRenderer.BOOK_LOCATION.texture();
    }

    public static ModelLayerLocation getModelLayerLocation(BlockState state){
        if(Backports.getValueOrElse(state, BlockStateProperties.HAS_BOOK, false)){
            return ModelLayers.BOOK;
        }
        else{
            return OBEClient.EMPTY_MODEL_LAYER_LOCATION;
        }
    }

    public static void transform(BlockState state, PoseStack poseStack){
        poseStack.translate(0.5F, 1.0625F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-state.getValue(LecternBlock.FACING).getClockWise().toYRot()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
        poseStack.translate(0.0F, -0.125F, 0.0F);
    }

    public static void setupAnim(ModelPart root){
        ModelPart leftLid = root.getChild("left_lid");
        ModelPart rightLid = root.getChild("right_lid");
        ModelPart leftPages = root.getChild("left_pages");
        ModelPart rightPages = root.getChild("right_pages");
        ModelPart flipPage1 = root.getChild("flip_page1");
        ModelPart flipPage2 = root.getChild("flip_page2");
        float openness = 1.2F;
        float pageFlip1 = 0.1F;
        float pageFlip2 = 0.9F;
        leftLid.yRot = (float) Math.PI + openness;
        rightLid.yRot = -openness;
        leftPages.yRot = openness;
        rightPages.yRot = -openness;
        flipPage1.yRot = openness - openness * 2.0F * pageFlip1;
        flipPage2.yRot = openness - openness * 2.0F * pageFlip2;
        leftPages.x = Mth.sin(openness);
        rightPages.x = Mth.sin(openness);
        flipPage1.x = Mth.sin(openness);
        flipPage2.x = Mth.sin(openness);
    }
}
