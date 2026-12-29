package fr.madu59.obe.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.model.object.cushion.CushionModel;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;

import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.bakery.RecordedQuad;
import fr.madu59.obe.client.model.bakery.Submit;

public class BlockEntityStateModel implements BlockStateModel{
    private final SimpleModelWrapper modelPart;
    private final Material.Baked particleMaterial;

    public BlockEntityStateModel(){
        this((TextureAtlasSprite) null);
    }

    public BlockEntityStateModel(TextureAtlasSprite particleMaterial){
        this.particleMaterial = new Material.Baked(particleMaterial, false);
        this.modelPart = null;
    }

    public BlockEntityStateModel(List<RecordedQuad> quads, Material.Baked particle, boolean ambientOcclusion){
        this.particleMaterial = particle;

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        for(RecordedQuad quad : quads){
            rotateQuad(quad.bakedQuad(), quad.pose(), bakedQuadsList);
        }

        QuadCollection collection = createQuadCollection(bakedQuadsList, null);
        this.modelPart = new SimpleModelWrapper(collection, ambientOcclusion, particle);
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

    private SimpleModelWrapper generateModel(Submit submit){
        ModelPart root = submit.model().root();

        ModCompat.applyEMFRestPose(root, submit);

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        getBakedQuads(bakedQuadsList, root, submit);

        QuadCollection collection = createQuadCollection(bakedQuadsList, submit.blockState());
        return new SimpleModelWrapper(collection, submit.ambientOcclusion(), submit.particle());
    }

    private void getBakedQuads(List<BakedQuad> output, ModelPart root, Submit submit) {

        Material.Baked bakedMat = new Material.Baked(submit.texture(), false);

        PoseStack poseStack = submit.poseStack();
        poseStack.pushPose();

        boolean shouldfixBfc = shouldFixBfc(submit);
        boolean isEmissive = isEmissive(submit);

        Transparency transparency = Transparency.NONE;
        if (submit.renderType().name.contains("_cutout") || submit.renderType().name.equals("eyes")) transparency = Transparency.TRANSPARENT;
        else if (submit.renderType().name.contains("_translucent")) transparency = Transparency.TRANSLUCENT;

        MaterialInfo matInfo = MaterialInfo.of(bakedMat, transparency, -1, isEmissive? Direction.UP : null, isEmissive? 15 : 0);

        bakeModelPart(root, output, poseStack, submit, matInfo, shouldfixBfc, "");
        poseStack.popPose();
    }

    public void bakeModelPart(ModelPart part, List<BakedQuad> output, PoseStack poseStack, Submit submit, MaterialInfo matInfo, boolean shouldfixBfc, String partName) {
        if (part.visible) {
            if (!part.cubes.isEmpty() || !part.children.isEmpty()) {
                poseStack.pushPose();
                part.translateAndRotate(poseStack);
                if (!part.skipDraw) {
                    PoseStack.Pose pose = poseStack.last();

                    for (int i = 0; i < part.cubes.size(); i++) {
                        bakeCube(part.cubes.get(i), output, pose, submit, matInfo, shouldfixBfc, partName);
                    }
                }

                for (Map.Entry<String, ModelPart> entry : part.children.entrySet()) {
                    bakeModelPart(entry.getValue(), output, poseStack, submit, matInfo, shouldfixBfc, entry.getKey());
                }

                poseStack.popPose();
            }
        }
    }

    public void bakeCube(ModelPart.Cube cube, List<BakedQuad> output, PoseStack.Pose pose, Submit submit, MaterialInfo matInfo, boolean shouldfixBfc, String partName) {

        Vector3f normal = new Vector3f();

        Vector3f[] positions = new Vector3f[4];
        long[] uvs = new long[4];

        Vector3f[] positionsCopy;
        long[] uvsCopy;

        for(ModelPart.Polygon polygon : cube.polygons){
            if (polygon.vertices().length != 4) continue;

            polygon.normal().mul(pose.normal(), normal);

            Direction dir = getDirection(normal);

            for (int i = 0; i < 4; i++) {
                ModelPart.Vertex vertex = polygon.vertices()[i];
                positions[i] = pose.pose().transformPosition(vertex.worldX(), vertex.worldY(), vertex.worldZ(), new Vector3f());

                float u = submit.texture().getU(vertex.u());
                float v = submit.texture().getV(vertex.v());
                uvs[i] = UVPair.pack(u, v);
            }

            if (shouldSkipQuad(polygon, positions, dir, submit.blockState(), partName)) continue;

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

            if(shouldfixBfc){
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
    }

    private void rotateQuad(BakedQuad quad, PoseStack.Pose pose, List<BakedQuad> output) {
        Vector3f normal = new Vector3f();

        Vector3f[] positions = new Vector3f[4];
        long[] uvs = {quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3()};

        Vector3f[] positionsCopy;
        long[] uvsCopy;

        quad.direction().step().mul(pose.normal(), normal);

        Direction dir = getDirection(normal);

        for (int i = 0; i < 4; i++) {
            Vector3fc vertex = quad.position(i);
            positions[i] = pose.pose().transformPosition(vertex.x(), vertex.y(), vertex.z(), new Vector3f());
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
                quad.materialInfo()
        );
        output.add(baked);
    }

    private static boolean shouldFixBfc(Submit submit) {
        boolean shouldfixBfc = !submit.renderType().name.contains("_cull") || submit.renderType().name.contains("_no_cull");

        if (SettingsManager.MODEL_OPTIMIZATION.getValue()) {
            Block block = submit.blockState().getBlock();
            Model<?> model = submit.model();
            if(block instanceof ShulkerBoxBlock) shouldfixBfc = false;
            else if(block instanceof DecoratedPotBlock) shouldfixBfc = false;
            else if(block instanceof BellBlock) shouldfixBfc = false;
            else if(block instanceof LecternBlock) shouldfixBfc = false;
            else if(block instanceof BannerBlock) shouldfixBfc = false;
            else if(block instanceof BedBlock) shouldfixBfc = false;
            else if(block instanceof StandingSignBlock || block instanceof WallSignBlock) shouldfixBfc = false;
            else if(block instanceof CopperGolemStatueBlock) shouldfixBfc = false;
            else if(model instanceof CushionModel) shouldfixBfc = false;
        }
        return shouldfixBfc;
    }

    private static boolean isEmissive(Submit submit) {
        return submit.renderType().name.contains("eyes") || submit.renderType().name.contains("emissive");
    }

    private Direction getDirection(Vector3fc vec){
        return Direction.getApproximateNearest(vec.x(), vec.y(), vec.z());
    }

    private boolean shouldSkipQuad(Polygon polygon, Vector3f[] positions, Direction dir, BlockState state, String partName){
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
            if(!isFullBlockFaceQuad(positions, dir)) {
                for (Vector3f position : positions){
                    if(position.x() < -0.01f || position.x() > 1.01f || position.y() < -0.01f || position.y() > 1.01f || position.z() < -0.01f || position.z() > 1.01f){
                        return false;
                    }
                }
                return true;
            }
        }
        else if(state.getBlock() instanceof DecoratedPotBlock){
            boolean isAtBottom = true;
            for (Vector3f pos : positions) {
                if(pos.y() > 0.01f){
                    isAtBottom = false;
                    break;
                }
            }
            if(isAtBottom && dir == Direction.UP) return true;

            boolean isAtTop = true;
            for (Vector3f pos : positions) {
                if(pos.y() < 0.99f || pos.y() > 1.01f){
                    isAtTop = false;
                    break;
                }
            }
            if(isAtTop && dir == Direction.DOWN) return true;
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
        Vector3fc[] positions = {quad.position0(), quad.position1(), quad.position2(), quad.position3()};
        return isFullBlockFaceQuad(positions, dir);
    }

    private boolean isFullBlockFaceQuad(Vector3fc[] positions, Direction dir) {
        final float PLANE_EPSILON = 0.0008f;
        int faceAxis = dir.getAxis().ordinal();
        float plane = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1f : 0f;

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

    @Override
    public Material.Baked particleMaterial() {
        return particleMaterial;
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return 0;
    }
}