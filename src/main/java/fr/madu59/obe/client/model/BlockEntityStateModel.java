package fr.madu59.obe.client.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;

import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.model.bakery.RecordedQuad;
import fr.madu59.obe.client.model.bakery.Submit;
import fr.madu59.obe.client.util.Backports;

public class BlockEntityStateModel implements BakedModel{

    private static final FaceBakery FACE_BAKERY = new FaceBakery();

    private final SimpleBakedModel modelPart;
    private final TextureAtlasSprite particleMaterial;
    private boolean useAo = false;

    public BlockEntityStateModel(){
        this((TextureAtlasSprite) null);
    }

    public BlockEntityStateModel(TextureAtlasSprite particleMaterial){
        this.particleMaterial = particleMaterial;
        this.modelPart = null;
    }

    public BlockEntityStateModel(List<RecordedQuad> quads, TextureAtlasSprite particle, boolean ambientOcclusion){
        this.particleMaterial = particle;
        this.useAo = ambientOcclusion;

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        for(RecordedQuad quad : quads){
            rotateQuad(quad.bakedQuad(), quad.pose(), bakedQuadsList);
        }

        Map<Direction, List<BakedQuad>> dirs = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            dirs.put(dir, new ArrayList<>());
        }
        generateCullfaces(bakedQuadsList, dirs, null);
        this.modelPart = new SimpleBakedModel(bakedQuadsList, dirs, useAo, true, false, particle, null, null);
    }

    public BlockEntityStateModel(Submit submit){
        this.modelPart = generateModel(submit);
        this.particleMaterial = submit.particle();
    }

    private SimpleBakedModel generateModel(Submit submit){
        this.useAo = submit.ambientOcclusion();
        ModelPart root = submit.modelPart();

        ModCompat.applyEMFRestPose(root, submit);

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        getBakedQuads(bakedQuadsList, root, submit);

        Map<Direction, List<BakedQuad>> dirs = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            dirs.put(dir, new ArrayList<>());
        }
        generateCullfaces(bakedQuadsList, dirs, submit.blockState());
        return new SimpleBakedModel(bakedQuadsList, dirs, useAo, true, false, submit.particle(), null, null);
    }

    private void getBakedQuads(List<BakedQuad> output, ModelPart root, Submit submit) {

        Vector3f normal = new Vector3f();

        PoseStack poseStack = submit.poseStack();
        poseStack.pushPose();

        boolean shouldfixBfc = shouldFixBfc(submit);
        boolean isEmissive = isEmissive(submit);

        bakeModelPart(root, output, poseStack, submit, shouldfixBfc, isEmissive, "");
        poseStack.popPose();
    }

    public void bakeModelPart(ModelPart part, List<BakedQuad> output, PoseStack poseStack, Submit submit, boolean shouldfixBfc, boolean isEmissive, String partName) {
        if (part.visible){
        if(!part.cubes.isEmpty() || !part.children.isEmpty()) {
                poseStack.pushPose();
                part.translateAndRotate(poseStack);
                if(!part.skipDraw) {
                    PoseStack.Pose pose = poseStack.last();

                    for (int i = 0; i < part.cubes.size(); i++) {
                        bakeCube(part.cubes.get(i), output, pose, submit, shouldfixBfc, isEmissive, partName);
                    }
                }

                for (Map.Entry<String, ModelPart> entry : part.children.entrySet()) {
                    bakeModelPart(entry.getValue(), output, poseStack, submit, shouldfixBfc, isEmissive, entry.getKey());
                }

                poseStack.popPose();
            }
        }
    }

    public void bakeCube(ModelPart.Cube cube, List<BakedQuad> output, PoseStack.Pose pose, Submit submit, boolean shouldfixBfc, boolean isEmissive, String partName) {

        Vector3f normal = new Vector3f();

        Vector3f[] positions = new Vector3f[4];

        int color = convertColor(submit.tint());

        for(ModelPart.Polygon polygon : cube.polygons){
            if (polygon.vertices.length != 4) continue;

            polygon.normal.mul(pose.normal(), normal);

            Direction dir = getDirection(normal);

            int[] packedVerticesCopy = new int[32];
            int[] packedVertices = new int[32];

            for (int i = 0; i < 4; i++) {
                ModelPart.Vertex vertex = polygon.vertices[i];

                Vector3f pos = new Vector3f(vertex.pos);

                Vector3f vec = pose.pose().transformPosition(pos.mul(1.0F / 16.0F));

                float u = submit.texture().getU(vertex.u);
                float v = submit.texture().getV(vertex.v);

                int offset = i * 8;

                packedVertices[offset + 0] = Float.floatToRawIntBits(vec.x());
                packedVertices[offset + 1] = Float.floatToRawIntBits(vec.y());
                packedVertices[offset + 2] = Float.floatToRawIntBits(vec.z());

                packedVertices[offset + 3] = color;

                packedVertices[offset + 4] = Float.floatToRawIntBits(u);
                packedVertices[offset + 5] = Float.floatToRawIntBits(v);

                packedVertices[offset + 6] = isEmissive? LightTexture.pack(15, 15) : 0;
                packedVertices[offset + 7] = 0;

                positions[i] = vec;
            }

            if (shouldSkipQuad(polygon, positions, dir, submit.blockState(), partName)) continue;

            if(isAxisAlignedRectangle(positions)){
                FACE_BAKERY.recalculateWinding(packedVertices, dir);
            }

            BakedQuad baked = new BakedQuad(
                packedVertices,
                -1,
                dir,
                submit.texture(),
                !isEmissive
            );
            output.add(baked);

            if(shouldfixBfc){
                // Same geometry but with inverted winding order so they are visible from the other side of the modelPart
                packedVerticesCopy = packedVertices.clone();
                if(isAxisAlignedRectangle(positions)){
                    FACE_BAKERY.recalculateWinding(packedVerticesCopy, dir.getOpposite());
                }
                else{
                    for (int i = 0; i < 4; i++) {
                            int srcOffset = i * 8;
                            int destOffset = ((4 - i) % 4) * 8;
                            System.arraycopy(packedVerticesCopy, srcOffset, packedVertices, destOffset, 8);
                        }
                }

                baked = new BakedQuad(
                    packedVerticesCopy,
                -1,
                    dir.getOpposite(),
                    submit.texture(),
                    !isEmissive
                );
                output.add(baked);
            }
        }
    }

    private void rotateQuad(BakedQuad quad, PoseStack.Pose pose, List<BakedQuad> output) {
        Vector3f normal = new Vector3f();

        Vector3f[] positions = new Vector3f[4];

        int[] packedVertices = new int[32];

        quad.getDirection().step().mul(pose.normal(), normal);

        Direction dir = getDirection(normal);

        for (int i = 0; i < 4; i++) {
            Vector3fc vertex = Backports.getPos(quad, i);
            Vector3f vec = pose.pose().transformPosition(vertex.x(), vertex.y(), vertex.z(), new Vector3f());

            int offset = i * 8;
            packedVertices[offset + 0] = Float.floatToRawIntBits(vec.x());
            packedVertices[offset + 1] = Float.floatToRawIntBits(vec.y());
            packedVertices[offset + 2] = Float.floatToRawIntBits(vec.z());

            packedVertices[offset + 3] = -1;

            packedVertices[offset + 4] = quad.getVertices()[offset + 4];
            packedVertices[offset + 5] = quad.getVertices()[offset + 5];

            packedVertices[offset + 6] = 0;
            packedVertices[offset + 7] = 0;

            positions[i] = vec;
        }

        if(isAxisAlignedRectangle(positions)){
            FACE_BAKERY.recalculateWinding(packedVertices, dir);
        }

        BakedQuad baked = new BakedQuad(
                packedVertices,
                quad.getTintIndex(),
                dir,
                quad.getSprite(),
                quad.isShade()
        );
        output.add(baked);
    }

    private static boolean shouldFixBfc(Submit submit) {
        boolean shouldfixBfc = !submit.renderType().toString().contains("_cull") || submit.renderType().toString().contains("_no_cull");

        if (SettingsManager.MODEL_OPTIMIZATION.getValue()) {
            Block block = submit.blockState().getBlock();
            if(block instanceof ShulkerBoxBlock) shouldfixBfc = false;
            else if(block instanceof DecoratedPotBlock) shouldfixBfc = false;
            else if(block instanceof BellBlock) shouldfixBfc = false;
            else if(block instanceof LecternBlock) shouldfixBfc = false;
            else if(block instanceof BannerBlock) shouldfixBfc = false;
            else if(block instanceof BedBlock) shouldfixBfc = false;
            else if(block instanceof StandingSignBlock || block instanceof WallSignBlock) shouldfixBfc = false;
        }
        return shouldfixBfc;
    }

    private static boolean isEmissive(Submit submit) {
        return submit.renderType().toString().contains("eyes") || submit.renderType().toString().contains("emissive");
    }

    private Direction getDirection(Vector3fc vec){
        return Direction.getNearest(vec.x(), vec.y(), vec.z());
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

    private void generateCullfaces(List<BakedQuad> quads, Map<Direction, List<BakedQuad>> dirs, BlockState state) {

        for(Map.Entry<Direction, List<BakedQuad>> entry : dirs.entrySet()){
            if(entry.getValue() == null) dirs.put(entry.getKey(), new ArrayList<>());
        }

        List<BakedQuad> unculledQuads = new ArrayList<>();
        for (BakedQuad quad : quads) {
            if (quad == null) {
                continue;
            }

            if (SettingsManager.GENERATE_CULLFACES.getValue()) {
                Direction dir = quad.getDirection();
                if (isFullBlockFaceQuad(quad, dir)) {
                    dirs.get(dir).add(quad);
                } else {
                    unculledQuads.add(quad);
                }
            } else {
                unculledQuads.add(quad);
            }
        }
        quads.clear();
        quads.addAll(unculledQuads);
    }

    private boolean isFullBlockFaceQuad(BakedQuad quad, Direction dir) {
        Vector3fc[] positions = {Backports.getPos(quad, 0), Backports.getPos(quad, 1), Backports.getPos(quad, 2), Backports.getPos(quad, 3)};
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
    public TextureAtlasSprite getParticleIcon() {
        return particleMaterial;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        List<BakedQuad> output = new ArrayList<>();
        if (modelPart == null) return output;

        List<BakedQuad> quads = modelPart.getQuads(state, side, random);
        if (quads != null) output.addAll(quads);
        return output;
    }

    @Override
    public ItemTransforms getTransforms() {
        return null;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return useAo;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public ItemOverrides getOverrides() {
        return null;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
    }

    private static boolean isAxisAlignedRectangle(Vector3f[] pos) {
        float eps = 0.0001f;

        boolean sameX = Math.abs(pos[0].x() - pos[1].x()) < eps && Math.abs(pos[0].x() - pos[2].x()) < eps && Math.abs(pos[0].x() - pos[3].x()) < eps;
        boolean sameY = Math.abs(pos[0].y() - pos[1].y()) < eps && Math.abs(pos[0].y() - pos[2].y()) < eps && Math.abs(pos[0].y() - pos[3].y()) < eps;
        boolean sameZ = Math.abs(pos[0].z() - pos[1].z()) < eps && Math.abs(pos[0].z() - pos[2].z()) < eps && Math.abs(pos[0].z() - pos[3].z()) < eps;

        if (!sameX && !sameY && !sameZ) {
            return false;
        }

        for (int i = 0; i < 4; i++) {
            Vector3f p1 = pos[i];
            Vector3f p2 = pos[(i + 1) % 4];

            float dx = Math.abs(p2.x() - p1.x());
            float dy = Math.abs(p2.y() - p1.y());
            float dz = Math.abs(p2.z() - p1.z());

            int zeroComponents = 0;
            if (dx < eps) zeroComponents++;
            if (dy < eps) zeroComponents++;
            if (dz < eps) zeroComponents++;

            if (zeroComponents < 2) {
                return false;
            }
        }

        return true;
    }

    private static int convertColor(int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        return 0xFF000000 | b << 16 | g << 8 | r;
    }
}