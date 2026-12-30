package fr.madu59.obe.client.model.bakery;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BannerFlagModel;
import net.minecraft.client.model.ChestModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.BlockEntityStateModel;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.renderer.entity.ext.EntityExt;
import fr.madu59.obe.client.resources.ResourceUtil;
import fr.madu59.obe.client.util.blockentity.SkullBlockUtil;
import fr.madu59.obe.client.util.model.ModelUtil;

import org.jetbrains.annotations.Nullable;

public class MyOwnCollector {
    public List<BlockStateModel> models = new ArrayList<>();
    private TextureAtlasSprite particleMaterial = null;
    private BlockState blockState = Blocks.AIR.defaultBlockState();
    private boolean ambientOcclusion = true;
    private int order = 0;
    private BlockEntity blockEntity = null;
    private Entity entity = null;
    private final List<RecordedQuad> quads = new ArrayList<>();

    public void submitModelPart(ModelPart modelPart, PoseStack poseStack, RenderType renderType, @Nullable TextureAtlasSprite sprite, int tint) {
        Model.Simple model = new Model.Simple(modelPart, var1 -> renderType);
        this.submitModel(model, poseStack, renderType, resolveSprite(renderType, sprite), tint);
    }

    public void submitModel(Model model, PoseStack poseStack, RenderType renderType, @Nullable TextureAtlasSprite sprite, int tint) {
        submitModel(model, poseStack, renderType, resolveSprite(renderType, sprite), tint);
    }

    public BlockStateModel[] getModels(){
        if(!quads.isEmpty()) models.add(new BlockEntityStateModel(quads, particleMaterial, ambientOcclusion));
        BlockStateModel[] array = this.models.toArray(new BlockStateModel[0]);
        this.clear();
        return array;
    }

    public void clear(){
        this.models.clear();
        this.order = 0;
        this.blockState = Blocks.AIR.defaultBlockState();
        this.particleMaterial = null;
        this.ambientOcclusion = true;
        this.blockEntity = null;
        this.entity = null;
        this.quads.clear();
    }

    public void setParticleMaterial(TextureAtlasSprite particleMaterial){
        this.particleMaterial = particleMaterial;
    }

    public void setBlockState(BlockState blockState){
        this.blockState = blockState;
    }

    public void setAmbientOcclusion(boolean ambientOcclusion){
        this.ambientOcclusion = ambientOcclusion;
    }

    public void setBlockEntity(BlockEntity blockEntity){
        this.blockEntity = blockEntity;
    }

    public void setEntity(Entity entity){
        this.entity = entity;
    }

    public void putQuad(RecordedQuad quad){
        this.quads.add(quad);
    }

    public void submitModel(Model model, PoseStack poseStack, RenderType renderType, ResourceLocation texture, int tint) {
        if(model instanceof BannerFlagModel) return;
        if ((tint & 0xFF000000) != 0xFF000000){
            throwOrFail("Unsupported translucent tint");
            return;
        }
        if(renderType.getName().contains("glint")) {
            throwOrFail("Unsupported glint model");
            return;
        }
        if(blockEntity instanceof BannerBlockEntity){
            if(model instanceof Model.Simple) {
                throwOrFail("Unsupported banner model");
                return;
            }
        }
        else if(model instanceof ChestModel) {
            model.resetPose();
        }
        else if(model instanceof ShulkerBoxRenderer.ShulkerBoxModel){
            model.resetPose();
            if(SettingsManager.SHULKER_BOX_BLOCK_STATE_CULLING.getValue()) {
                float scale = 1f / 0.9995f;
                poseStack.translate(0f, 1f, 0f);
                poseStack.scale(scale, scale, scale);
                poseStack.translate(0f, -1f, 0f);
            }
        }
        else if(model instanceof SkullModel){
            if(this.blockState.getBlock() instanceof WallSkullBlock skull && (skull.getType() == SkullBlock.Types.SKELETON || skull.getType() == SkullBlock.Types.WITHER_SKELETON)) {
                float scale = 0.9995f;
                poseStack.translate(0f, -0.25f, 0f);
                poseStack.scale(scale, scale, scale);
                poseStack.translate(0f, 0.25f, 0f);
            }
            else if(this.blockEntity instanceof SkullBlockEntity skullBe && this.blockState.getBlock() instanceof AbstractSkullBlock skull && skull.getType() == SkullBlock.Types.PLAYER) {
                ResolvableProfile profile = skullBe.getOwnerProfile();
                if(profile != null) {
                    if(!SettingsManager.CUSTOM_SKULLS.getValue()) throw new IllegalStateException("Missing texture in atlas for: " + texture);
                    ResourceLocation blockTexture = SkullBlockUtil.getBuiltInTexture(skullBe);
                    if(blockTexture == null) throw new IllegalStateException("Missing texture in atlas for: " + blockTexture);
                    texture = blockTexture;
                }
            }
        }
        if(texture == null || ResourceUtil.getSprite(texture) == ResourceUtil.getSprite(MissingTextureAtlasSprite.getLocation())) {
            throwOrFail("Missing texture in atlas for: " + texture);
            return;
        }
        Submit submit = new Submit(model, renderType, ResourceUtil.getSprite(texture), poseStack, this.particleMaterial, this.blockState, this.ambientOcclusion, this.blockEntity, tint, ModelUtil.isCull(renderType, this.blockState, model), ModelUtil.isEmissive(renderType));
        models.add(new BlockEntityStateModel(submit));
    }

    @Nullable
    private static ResourceLocation resolveSprite(RenderType renderType, @Nullable TextureAtlasSprite atlasSprite) {
        if(atlasSprite != null){
            return atlasSprite.contents().name();
        }

        if (!(renderType instanceof RenderType.CompositeRenderType composite)) {
            return null;
        }

        RenderStateShard.EmptyTextureStateShard textureState = composite.state.textureState;
        if (textureState instanceof RenderStateShard.TextureStateShard single) {
            return single.cutoutTexture().orElse(null);
        }
        if (textureState instanceof RenderStateShard.MultiTextureStateShard multi) {
            return null;
        }

        return null;
    }

    public void throwOrFail(String message) {
        if(this.blockEntity != null){
            if(((BlockEntityExt) this.blockEntity).obe$canFailBake()) return;
        }
        if(this.entity != null){
            if(((EntityExt) this.entity).obe$canFailBake()) return;
        }
        throw new IllegalStateException(message);
    }
}
