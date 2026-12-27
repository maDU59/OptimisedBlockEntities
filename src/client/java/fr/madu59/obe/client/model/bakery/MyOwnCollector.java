package fr.madu59.obe.client.model.bakery;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.model.object.bell.BellModel;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.resources.ResourceUtil;
import fr.madu59.obe.client.util.blockentity.SkullBlockUtil;

import org.jspecify.annotations.Nullable;

public class MyOwnCollector implements SubmitNodeCollector {
    public List<Submit> submits = new ArrayList<>();
    private Material.Baked particleMaterial = null;
    private BlockState blockState = Blocks.AIR.defaultBlockState();
    private boolean ambientOcclusion = true;
    private int order = 0;
    private BlockEntity blockEntity = null;
    private Entity entity = null;

    @Override
    public OrderedSubmitNodeCollector order(int order) {
        this.order = order;
        return this;
    }

    @Override
    public void submitShadow(PoseStack poseStack, float radius, List<EntityRenderState.ShadowPiece> pieces) {

    }

    @Override
    public void submitNameTag(PoseStack poseStack, @Nullable Vec3 nameTagAttachment, int offset, Component name, boolean seeThrough, int lightCoords, double distanceToCameraSq, CameraRenderState camera) {

    }

    @Override
    public void submitText(PoseStack poseStack, float x, float y, FormattedCharSequence string, boolean dropShadow, Font.DisplayMode displayMode, int lightCoords, int color, int backgroundColor, int outlineColor) {

    }

    @Override
    public void submitFlame(PoseStack poseStack, EntityRenderState renderState, Quaternionf rotation) {

    }

    @Override
    public void submitLeash(PoseStack poseStack, EntityRenderState.LeashState leashState) {

    }

    @Override
    public <S> void submitModel(final Model<? super S> model, final S state, final PoseStack poseStack, final Identifier texture, final int lightCoords, final int overlayCoords, final int outlineColor, final ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        this.submitModel(model, state, poseStack, model.renderType(texture), texture, -1);
    }

    @Override
    public <S> void submitModel(final Model<S> model, final S state, final PoseStack poseStack, final int lightCoords, final int overlayCoords, final int tintedColor, final SpriteId sprite, final SpriteGetter sprites, final int outlineColor, final ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        this.submitModel(model, state, poseStack, sprite.renderType(model.renderType()), sprite.texture(), tintedColor);
    }

    @Override
    public void submitModelPart(ModelPart modelPart, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayCoords, @Nullable TextureAtlasSprite sprite, boolean sheeted, boolean hasFoil, int tintedColor, ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay, int outlineColor) {
        if(hasFoil){
            throw new IllegalStateException("Unsupported foil model");
        }
        Model.Simple model = new Model.Simple(modelPart, var1 -> renderType);
        this.submitModel(model, Unit.INSTANCE, poseStack, renderType, lightCoords, overlayCoords, tintedColor, sprite, outlineColor, crumblingOverlay);
    }

    @Override
    public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {

    }

    @Override
    public <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayCoords, int tintedColor, @Nullable TextureAtlasSprite sprite, int outlineColor, final ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        this.submitModel(model, state, poseStack, renderType, resolveSprite(renderType, sprite), tintedColor);
    }

    @Override
    public void submitBlockModel(PoseStack poseStack, RenderType renderType, List<BlockStateModelPart> parts, int[] tintLayers, int lightCoords, int overlayCoords, int outlineColor) {

    }

    @Override
    public void submitBreakingBlockModel(PoseStack poseStack, BlockStateModel model, long seed, int progress) {

    }

    @Override
    public void submitItem(PoseStack poseStack, ItemDisplayContext displayContext, int lightCoords, int overlayCoords, int outlineColor, int[] tintLayers, List<BakedQuad> quads, ItemStackRenderState.FoilType foilType) {

    }

    @Override
    public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {

    }

    @Override
    public void submitParticleGroup(ParticleGroupRenderer particleGroupRenderer) {

    }

    public Submit[] getSubmits(){
        Submit[] array = this.submits.toArray(new Submit[0]);
        this.clear();
        return array;
    }

    public void clear(){
        this.submits.clear();
        this.order = 0;
        this.blockState = Blocks.AIR.defaultBlockState();
        this.particleMaterial = null;
        this.ambientOcclusion = true;
        this.blockEntity = null;
        this.entity = null;
    }

    public void setParticleMaterial(Material.Baked particleMaterial){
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

    private <S> void submitModel(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, Identifier texture, int tint) {
        if(tint != -1 && tint != 0xFFFFFF) {
            throw new IllegalStateException("Unsupported tinted model");
        }
        if(model instanceof BannerFlagModel) return;
        else if(model instanceof ChestModel){
            if(state instanceof Float) {
                state = (S) Float.valueOf(0f);
            }
        }
        else if(model instanceof ShulkerBoxRenderer.ShulkerBoxModel){
            if(state instanceof Float) {
                state = (S) Float.valueOf(0f);
            }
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
                    Identifier blockTexture = SkullBlockUtil.getBuiltInTexture(skullBe);
                    if(blockTexture == null) throw new IllegalStateException("Missing texture in atlas for: " + blockTexture);
                    texture = blockTexture;
                }
            }
        }
        else if(model instanceof BellModel){
            if(state instanceof BellModel.State) {
                state = (S) new BellModel.State(0, null);
            }
        }
        if(texture == null || ResourceUtil.getSprite(texture) == ResourceUtil.getSprite(MissingTextureAtlasSprite.getLocation())) {
            throw new IllegalStateException("Missing texture in atlas for: " + texture);
        }
        model.setupAnim(state);
        submits.add(new Submit(model, renderType, ResourceUtil.getSprite(texture), poseStack.last().copy(), this.particleMaterial, this.blockState, this.ambientOcclusion, this.blockEntity));
    }

    private <S> void submitModelPart(Model<? super S> model, S state, PoseStack poseStack, RenderType renderType, Identifier texture, int tint) {
        if(tint != -1 && tint != 0xFFFFFF) {
            throw new IllegalStateException("Unsupported tinted model");
        }
        if(model instanceof BannerFlagModel) return;
        else if(model instanceof ChestModel){
            if(state instanceof Float) {
                state = (S) Float.valueOf(0f);
            }
        }
        else if(model instanceof ShulkerBoxRenderer.ShulkerBoxModel){
            if(state instanceof Float) {
                state = (S) Float.valueOf(0f);
            }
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
                    Identifier blockTexture = SkullBlockUtil.getBuiltInTexture(skullBe);
                    if(blockTexture == null) throw new IllegalStateException("Missing texture in atlas for: " + blockTexture);
                    texture = blockTexture;
                }
            }
        }
        else if(model instanceof BellModel){
            if(state instanceof BellModel.State) {
                state = (S) new BellModel.State(0, null);
            }
        }
        if(texture == null || ResourceUtil.getSprite(texture) == ResourceUtil.getSprite(MissingTextureAtlasSprite.getLocation())) {
            throw new IllegalStateException("Missing texture in atlas for: " + texture);
        }
        model.setupAnim(state);
        submits.add(new Submit(model, renderType, ResourceUtil.getSprite(texture), poseStack.last().copy(), this.particleMaterial, this.blockState, this.ambientOcclusion, this.blockEntity));
    }

    @Nullable
    private static Identifier resolveSprite(RenderType renderType, @Nullable TextureAtlasSprite atlasSprite) {
        if(atlasSprite != null){
            return atlasSprite.contents().name();
        }

        RenderSetup.TextureBinding binding = renderType.state.textures.get("Sampler0");
        if (binding != null) {
            return renderType.state.textures.get("Sampler0").location;
        }

        return null;
    }
}
