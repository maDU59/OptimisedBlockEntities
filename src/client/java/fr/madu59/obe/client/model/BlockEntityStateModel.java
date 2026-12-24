package fr.madu59.obe.client.model;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.OBEClient;
import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.bakery.Submit;
import fr.madu59.obe.client.resources.ResourceUtil;

public class BlockEntityStateModel implements BlockStateModel{
    private final SimpleModelWrapper modelPart;
    private final Material.Baked particleMaterial;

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
        this.particleMaterial = submit.particle();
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

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        getBakedQuads(bakedQuadsList, root, poseStack, sprite, state);

        QuadCollection collection = createQuadCollection(bakedQuadsList, state);
        return new SimpleModelWrapper(collection, useAo, particleMaterial);
    }

    private SimpleModelWrapper generateModel(Submit submit){
        ModelPart root = submit.model().root();

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        getBakedQuads(bakedQuadsList, root, submit);

        QuadCollection collection = createQuadCollection(bakedQuadsList, submit.blockState());
        return new SimpleModelWrapper(collection, submit.ambientOcclusion(), submit.particle());
    }

    private boolean shouldAddModelPart(BlockState state, String key) {
        if(state == null || key == null) return true;
        if(state.getBlock() instanceof DecoratedPotBlock){
            return !(key.equals("back") || key.equals("left") || key.equals("right"));
        }
        return true;
    }

    private void getBakedQuads(List<BakedQuad> output, ModelPart part, PoseStack poseStack, TextureAtlasSprite sprite, BlockState state){

        Material.Baked bakedMat = new Material.Baked(sprite, false);

        Vector3f normal = new Vector3f();

        part.visit(poseStack, (pose, partPath, cubeIndex, cube) -> {

            String partName = partPath.substring(partPath.lastIndexOf('/') + 1);

            if(!shouldAddModelPart(state, partName)) return;

            boolean fixBfc = shouldFixBFC(state, partName);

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

    private void getBakedQuads(List<BakedQuad> output, ModelPart part, Submit submit){

        TextureAtlasSprite sprite = submit.texture();

        Material.Baked bakedMat = new Material.Baked(sprite, false);

        Vector3f normal = new Vector3f();

        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.last().set(submit.pose());

        boolean shouldfixBfc = !submit.renderType().name.contains("_cull");

        if (SettingsManager.MODEL_OPTIMIZATION.getValue()) {
            Block block = submit.blockState().getBlock();
            if(block instanceof ShulkerBoxBlock) shouldfixBfc = false;
            else if(block instanceof DecoratedPotBlock) shouldfixBfc = false;
            else if(block instanceof LecternBlock) shouldfixBfc = false;
            else if(block instanceof BannerBlock) shouldfixBfc = false;
            else if(block instanceof BedBlock) shouldfixBfc = false;
            else if(block instanceof StandingSignBlock || block instanceof WallSignBlock) shouldfixBfc = false;
            else if(block instanceof CopperGolemStatueBlock) shouldfixBfc = false;
        }

        boolean shouldfixBfcFinal = shouldfixBfc;

        part.visit(poseStack, (pose, partPath, cubeIndex, cube) -> {

            String partName = partPath.substring(partPath.lastIndexOf('/') + 1);

            Transparency transparency = Transparency.NONE;
            if(submit.renderType().name.contains("_cutout")) transparency = Transparency.TRANSPARENT;
            else if(submit.renderType().name.contains("_solid")) transparency = Transparency.NONE;
            else if(submit.renderType().name.contains("_translucent")) transparency = Transparency.TRANSLUCENT;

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

                if (shouldSkipQuad(polygon, positions, submit.blockState(), partName)) continue;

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

                if(shouldfixBfcFinal){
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


    private QuadCollection createQuadCollection(Iterable<BakedQuad> quads, BlockState state) {
        QuadCollection.Builder builder = new QuadCollection.Builder();

        for (BakedQuad quad : quads) {
            if (quad == null) {
                continue;
            }

            if (SettingsManager.GENERATE_CULLFACES.getValue()) {
                Direction dir = quad.direction();
                if (isFullBlockFaceQuad(quad, dir)) {
                    builder.addCulledFace(dir, quad);
                } else {
                    builder.addUnculledFace(quad);
                }
            } else {
                builder.addUnculledFace(quad);
            }
        }

        return builder.build();
    }

    private boolean isFullBlockFaceQuad(BakedQuad quad, Direction dir) {
        final float PLANE_EPSILON = 0.0008f;
        int faceAxis = dir.getAxis().ordinal();
        float plane = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1f : 0f;

        Vector3fc[] positions = {quad.position0(), quad.position1(), quad.position2(), quad.position3()};

        for (Vector3fc pos : positions) {
            if (Math.abs(pos.get(faceAxis) - plane) >= PLANE_EPSILON) {
                return false;
            }

            for (int axis = 0; axis < 3; axis++) {
                float coord = pos.get(axis);
                if (coord < -PLANE_EPSILON || coord > 1f + PLANE_EPSILON) {
                    return false;
                }
            }
        }

        return true;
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

        return createQuadCollection(List.of(out), state);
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