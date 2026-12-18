package fr.madu59.obe.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import fr.madu59.obe.client.OBEClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.world.level.block.*;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.vertex.PoseStack;

import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.bakery.Submit;
import fr.madu59.obe.client.resources.ResourceUtil;
import net.irisshaders.iris.mixin.rendertype.RenderTypeAccessor;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class BlockEntityStateModel implements BlockStateModel{
    private final SimpleModelWrapper modelPart;
    private final Material.Baked particleMaterial;

    public BlockEntityStateModel(ModelLayerLocation modelLayerLocation, Identifier texture, boolean useAo, BlockState state, Material.Baked particleMaterial){
        this(modelLayerLocation, texture, new PoseStack(), useAo, state, particleMaterial);
    }

    public BlockEntityStateModel(ModelLayerLocation modelLayerLocation, Identifier texture, PoseStack poseStack, boolean useAo, BlockState state, Material.Baked particleMaterial){
        if(modelLayerLocation == OBEClient.EMPTY_MODEL_LAYER_LOCATION){
            this.particleMaterial = null;
            this.modelPart = null;
        }
        else {
            TextureAtlasSprite sprite = ResourceUtil.getSprite(texture);
            this.particleMaterial = particleMaterial;
            this.modelPart = generateModel(modelLayerLocation, sprite, poseStack, useAo, state);
        }
    }

    public BlockEntityStateModel(QuadCollection quadCollection, PoseStack poseStack, boolean useAo, BlockState state, Material.Baked particleMaterial){
        this.particleMaterial = particleMaterial;

        if(poseStack != null) quadCollection = rotateQuadCollection(quadCollection, poseStack, state);

        this.modelPart = new SimpleModelWrapper(quadCollection, useAo, particleMaterial);
    }

    public BlockEntityStateModel(){
        this((TextureAtlasSprite) null);
    }

    public BlockEntityStateModel(TextureAtlasSprite particleMaterial){
        this.particleMaterial = new Material.Baked(particleMaterial, false);
        this.modelPart = null;
    }

    public BlockEntityStateModel(Submit submit){
        this.modelPart = generateModel(submit);
        this.particleMaterial = new Material.Baked(null, false);
    }


    @Override
    public void collectParts(RandomSource randomSource, List<BlockStateModelPart> output) {
        if (modelPart == null) return;

        long seed = randomSource.nextLong();

        randomSource.setSeed(seed);
        output.add(modelPart);
    }

    private SimpleModelWrapper generateModel(ModelLayerLocation modelLayerLocation, TextureAtlasSprite sprite, PoseStack poseStack, boolean useAo, BlockState state){
        ModelPart root = ResourceUtil.bakeLayer(modelLayerLocation, state);

        ModCompat.applyEMFRestPose(root, state);

        Map<String, ModelPart> children = root.children;
        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        children.forEach((key, part) -> {
            if(shouldAddModelPart(key, state)) {
                getBakedQuads(bakedQuadsList, part, poseStack, sprite, key, state);
            }
        });

        QuadCollection collection = createQuadCollection(bakedQuadsList);
        return new SimpleModelWrapper(collection, useAo, particleMaterial);
    }

    private SimpleModelWrapper generateModel(Submit submit){
        ModelPart root = submit.model().root();

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        getBakedQuads(bakedQuadsList, root, submit);

        QuadCollection collection = createQuadCollection(bakedQuadsList);
        return new SimpleModelWrapper(collection, true, particleMaterial);
    }

    private boolean shouldAddModelPart(String key, BlockState state) {
        if(state == null || key == null) return true;
        if(state.getBlock() instanceof DecoratedPotBlock){
            return !(key.equals("back") || key.equals("left") || key.equals("right"));
        }
        return true;
    }

    private void getBakedQuads(List<BakedQuad> output, ModelPart part, PoseStack poseStack, TextureAtlasSprite sprite, String partName, BlockState state){

        boolean fixBfc = shouldFixBFC(state, partName);

        Material.Baked bakedMat = new Material.Baked(sprite, false);

        Vector3f normal = new Vector3f();

        part.visit(poseStack, (pose, partPath, cubeIndex, cube) -> {

            Transparency transparency = Transparency.TRANSPARENT;

            if(state != null && state.getBlock() instanceof AbstractSkullBlock && partPath.isEmpty()){
                transparency = Transparency.NONE;
            }

            MaterialInfo matInfo = MaterialInfo.of(bakedMat, transparency, -1, null, 0);

            Vector3f[] positions = new Vector3f[4];
            long[] uvs = new long[4];

            Vector3f[] positionsCopy = new Vector3f[4];
            long[] uvsCopy = new long[4];

            for(ModelPart.Polygon polygon : cube.polygons){
                if (polygon.vertices().length != 4) continue;

                polygon.normal().mul(pose.normal(), normal);
                
                Direction dir = getDirection(normal);

                for (int i = 0; i < 4; i++) {
                    ModelPart.Vertex vertex = polygon.vertices()[i];
                    // From ModelPart#getExtentsForGui
                    positions[i] = pose.pose().transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), new Vector3f());

                    float u = sprite.getU(vertex.u());
                    float v = sprite.getV(vertex.v());
                    uvs[i] = UVPair.pack(u, v);
                }

                if (shouldSkipQuad(polygon, positions, state, partName)) continue;

                positionsCopy = positions.clone();
                uvsCopy = uvs.clone();                
                try{
                    FaceBakery.recalculateWinding(positions, uvs, dir);
                }
                catch(Exception e){
                    positions = positionsCopy;
                    uvs = uvsCopy;
                }

                BakedQuad baked = new BakedQuad(
                        positions[0], positions[1], positions[2], positions[3],
                        uvs[0], uvs[1], uvs[2], uvs[3],
                        dir,
                        matInfo
                );
                output.add(baked);

                if(fixBfc){
                    // Same geometry but with inverted winding order so they are visible from the other side of the model
                    positionsCopy = positions.clone();
                    uvsCopy = uvs.clone();
                    try{
                        FaceBakery.recalculateWinding(positions, uvs, dir.getOpposite());
                    }
                    catch(Exception e){
                        positions = new Vector3f[] { positionsCopy[0], positionsCopy[3], positionsCopy[2], positionsCopy[1] };
                        uvs = new long[] { uvsCopy[0], uvsCopy[3], uvsCopy[2], uvsCopy[1] };
                    }

                    baked = new BakedQuad(positions[0], positions[1], positions[2], positions[3], uvs[0], uvs[1], uvs[2], uvs[3], dir.getOpposite(), matInfo);
                    output.add(baked);
                }
            }
        });
    }

    @Nullable
    private static TextureAtlasSprite resolveSprite(RenderType renderType, @Nullable UvMapping uvMapping) {
        if (uvMapping == null) {
            return ResourceUtil.getSprite(renderType.state.textures.get("Sampler0").location);
        }

        if (uvMapping instanceof TextureAtlasSprite sprite) {
            return ResourceUtil.getSprite(sprite.contents().name());
        }

        var binding = renderType.state.textures.get("Sampler0");
        if (binding == null) {
            return null;
        }

        TextureHandle texture = Minecraft.getInstance().getTextureManager().getTexture(binding.location);
        if (!(texture instanceof TextureAtlas atlas)) {
            return null;
        }

        float u = uvMapping.getU(0.5f);
        float v = uvMapping.getV(0.5f);

        for (TextureAtlasSprite sprite : atlas.texturesByName.values()) {
            if (u >= sprite.getU0() && u <= sprite.getU1() && v >= sprite.getV0() && v <= sprite.getV1()) {
                return ResourceUtil.getSprite(sprite.contents().name());
            }
        }
        return null;
    }

    private void getBakedQuads(List<BakedQuad> output, ModelPart part, Submit submit){

        boolean fixBfc = false;

        TextureAtlasSprite sprite = resolveSprite(submit.renderType(), submit.uvMapping());

        Material.Baked bakedMat = new Material.Baked(sprite, false);

        Vector3f normal = new Vector3f();

        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.last().set(submit.pose());

        part.visit(poseStack, (pose, partPath, cubeIndex, cube) -> {

            Transparency transparency = Transparency.TRANSPARENT;

            MaterialInfo matInfo = MaterialInfo.of(bakedMat, transparency, -1, null, 0);

            Vector3f[] positions = new Vector3f[4];
            long[] uvs = new long[4];

            Vector3f[] positionsCopy = new Vector3f[4];
            long[] uvsCopy = new long[4];

            for(ModelPart.Polygon polygon : cube.polygons){
                if (polygon.vertices().length != 4) continue;

                polygon.normal().mul(pose.normal(), normal);

                Direction dir = getDirection(normal);

                for (int i = 0; i < 4; i++) {
                    ModelPart.Vertex vertex = polygon.vertices()[i];
                    // From ModelPart#getExtentsForGui
                    positions[i] = pose.pose().transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), new Vector3f());

                    float u = sprite.getU(vertex.u());
                    float v = sprite.getV(vertex.v());
                    uvs[i] = UVPair.pack(u, v);
                }

                positionsCopy = positions.clone();
                uvsCopy = uvs.clone();
                try{
                    FaceBakery.recalculateWinding(positions, uvs, dir);
                }
                catch(Exception e){
                    positions = positionsCopy;
                    uvs = uvsCopy;
                }

                BakedQuad baked = new BakedQuad(
                        positions[0], positions[1], positions[2], positions[3],
                        uvs[0], uvs[1], uvs[2], uvs[3],
                        dir,
                        matInfo
                );
                output.add(baked);

                if(fixBfc){
                    // Same geometry but with inverted winding order so they are visible from the other side of the model
                    positionsCopy = positions.clone();
                    uvsCopy = uvs.clone();
                    try{
                        FaceBakery.recalculateWinding(positions, uvs, dir.getOpposite());
                    }
                    catch(Exception e){
                        positions = new Vector3f[] { positionsCopy[0], positionsCopy[3], positionsCopy[2], positionsCopy[1] };
                        uvs = new long[] { uvsCopy[0], uvsCopy[3], uvsCopy[2], uvsCopy[1] };
                    }

                    baked = new BakedQuad(positions[0], positions[1], positions[2], positions[3], uvs[0], uvs[1], uvs[2], uvs[3], dir.getOpposite(), matInfo);
                    output.add(baked);
                }
            }
        });
        poseStack.popPose();
    }

    private Direction getDirection(Vector3fc vec){
        return Direction.getApproximateNearest(vec.x(), vec.y(), vec.z());
    }

    private boolean shouldFixBFC(BlockState state, String key){
        if(key.endsWith("_nobfc")) return true;
        if(state != null && state.getBlock() instanceof AbstractSkullBlock) return true;
        return key.equals("vChains") || key.equals("normalChains");
    }

    private boolean shouldSkipQuad(Polygon polygon, Vector3f[] positions, BlockState state, String partName){
        if(!SettingsManager.MODEL_OPTIMIZATION.getValue() || state == null) return false;
        if(state.getBlock() instanceof ChestBlock || state.getBlock() instanceof EnderChestBlock){
            if(partName.equals("lid") || partName.equals("bottom")) {
                boolean isHorizontal = positions[0].y() == positions[1].y() && positions[1].y() == positions[2].y() && positions[2].y() == positions[3].y();

                if (isHorizontal) {
                    float yPos = positions[0].y();
                    return yPos <= (10.1f / 16f) && yPos >= (8.9f / 16f);
                }
            }
        }
        else if(state.getBlock() instanceof ShulkerBoxBlock){
            if (partName.equals("lid") || partName.equals("base")) {
                float threshold = 1f/32f;
                boolean touchesCorner = false;

                for (Vector3f pos : positions) {
                    boolean touchX = pos.x() <= threshold || pos.x() >= (1.0f - threshold);
                    boolean touchY = pos.y() <= threshold || pos.y() >= (1.0f - threshold);
                    boolean touchZ = pos.z() <= threshold || pos.z() >= (1.0f - threshold);

                    if (touchX && touchY && touchZ) {
                        touchesCorner = true;
                        break;
                    }
                }

                return !touchesCorner;
            }
        }
        return false;
    }


    private QuadCollection createQuadCollection(Iterable<BakedQuad> quads) {
        float PLANE_EPSILON = 0.0008f;
        QuadCollection.Builder builder = new QuadCollection.Builder();
        for (BakedQuad quad : quads) {
            if(quad != null) {
                if (SettingsManager.GENERATE_CULLFACES.getValue()) {
                    Direction face = null;

                    Direction dir = quad.direction();
                    int axis = dir.getAxis().ordinal();
                    float plane = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1f : 0f;
                    if (Math.abs(quad.position0().get(axis) - plane) < PLANE_EPSILON && Math.abs(quad.position1().get(axis) - plane) < PLANE_EPSILON && Math.abs(quad.position2().get(axis) - plane) < PLANE_EPSILON && Math.abs(quad.position3().get(axis) - plane) < PLANE_EPSILON) {
                        face = dir;
                    }

                    if(face == null) {
                        builder.addUnculledFace(quad);
                    } else {
                        builder.addCulledFace(face, quad);
                    }
                } else {
                    builder.addUnculledFace(quad);
                }
            }
        }
        return builder.build();
    }

    private QuadCollection rotateQuadCollection(QuadCollection quadCollection, PoseStack poseStack, BlockState state) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3fc normal = pose.normal();

        Vector3f[] positions = new Vector3f[4];
        long[] uvs = new long[4];

        Vector3f[] positionsCopy;
        long[] uvsCopy;

        List<BakedQuad> all = quadCollection.getAll();
        BakedQuad[] out = new BakedQuad[all.size()];

        for (int i = 0; i < out.length; i++) {
            BakedQuad q = all.get(i);

            positions[0] = matrix.transformPosition(new Vector3f(q.position0()));
            positions[1] = matrix.transformPosition(new Vector3f(q.position1()));
            positions[2] = matrix.transformPosition(new Vector3f(q.position2()));
            positions[3] = matrix.transformPosition(new Vector3f(q.position3()));
            uvs[0] = q.packedUV0();
            uvs[1] = q.packedUV1();
            uvs[2] = q.packedUV2();
            uvs[3] = q.packedUV3();

            Vector3fc d = q.direction().getUnitVec3f();
            float nx = normal.m00() * d.x() + normal.m10() * d.y() + normal.m20() * d.z();
            float ny = normal.m01() * d.x() + normal.m11() * d.y() + normal.m21() * d.z();
            float nz = normal.m02() * d.x() + normal.m12() * d.y() + normal.m22() * d.z();
            Direction dir = Direction.getApproximateNearest(nx, ny, nz);

            positionsCopy = positions.clone();
            uvsCopy = uvs.clone();
            try {
                FaceBakery.recalculateWinding(positions, uvs, dir);
            } catch (Exception e) {
                positions = positionsCopy;
                uvs = uvsCopy;
            }

            out[i] = new BakedQuad(positions[0], positions[1], positions[2], positions[3], uvs[0], uvs[1], uvs[2], uvs[3], dir, q.materialInfo());
        }

        return createQuadCollection(List.of(out));
    }

    @Override
    public Material.Baked particleMaterial() {
        return particleMaterial;
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return 0;
    }
}