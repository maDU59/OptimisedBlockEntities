package fr.madu59.obe.client.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import fr.madu59.obe.client.OBEClient;
import fr.madu59.obe.client.compat.ModCompat;
import fr.madu59.obe.client.config.SettingsManager;
import fr.madu59.obe.client.resources.ResourceUtil;
import fr.madu59.obe.client.util.Backports;

public class BlockEntityStateModel implements BakedModel{

    private static final FaceBakery FACE_BAKERY = new FaceBakery();

    private final SimpleBakedModel modelPart;
    private final TextureAtlasSprite particleMaterial;
    private final boolean useAo;

    public BlockEntityStateModel(ModelLayerLocation modelLayerLocation, ResourceLocation texture, PoseStack poseStack, boolean useAo, BlockState state, TextureAtlasSprite particleMaterial){
        if(modelLayerLocation == OBEClient.EMPTY_MODEL_LAYER_LOCATION){
            this.particleMaterial = null;
            this.modelPart = null;
            this.useAo = false;
        }
        else {
            TextureAtlasSprite sprite = ResourceUtil.getSprite(texture);
            this.particleMaterial = particleMaterial;
            this.useAo = useAo;
            this.modelPart = generateModel(modelLayerLocation, sprite, poseStack, useAo, state);
        }
    }

    public BlockEntityStateModel(List<BakedQuad> quads, PoseStack poseStack, boolean useAo, BlockState state, TextureAtlasSprite particleMaterial){
        this.particleMaterial = particleMaterial;
        this.useAo = useAo;

        if(poseStack != null) quads = rotateQuadCollection(quads, poseStack, state);

        Map<Direction, List<BakedQuad>> dirs = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            dirs.put(dir, new ArrayList<>());
        }
        this.modelPart = new SimpleBakedModel(quads, dirs, useAo, true, false, particleMaterial, null, null);
    }

    public BlockEntityStateModel(){
        this(null);
    }

    public BlockEntityStateModel(TextureAtlasSprite particleMaterial){
        this.particleMaterial = particleMaterial;
        this.modelPart = null;
        this.useAo = false;
    }


    private SimpleBakedModel generateModel(ModelLayerLocation modelLayerLocation, TextureAtlasSprite sprite, PoseStack poseStack, boolean useAo, BlockState state){
        ModelPart root = ResourceUtil.bakeLayer(modelLayerLocation, state);
        ModCompat.applyEMFRestPose(root, state);

        List<BakedQuad> bakedQuadsList = new ArrayList<>();
        getBakedQuads(bakedQuadsList, root, poseStack, sprite, state);

        Map<Direction, List<BakedQuad>> dirs = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            dirs.put(dir, new ArrayList<>());
        }
        generateCullfaces(bakedQuadsList, dirs, state);
        return new SimpleBakedModel(bakedQuadsList, dirs, useAo, true, false, particleMaterial, null, null);
    }

    private boolean shouldAddModelPart(BlockState state, String key){
        if(state == null || key == null) return true;
        else if(state.getBlock() instanceof DecoratedPotBlock){
            return !(key.equals("back") || key.equals("left") || key.equals("right"));
        }
        else if (state.getBlock() instanceof ShulkerBoxBlock) {
            return !key.equals("head");
        }
        else if(state.getBlock() instanceof WallHangingSignBlock){
            return !key.equals("vChains");
        }
        else if(state.getBlock() instanceof CeilingHangingSignBlock){
            boolean isAttached = state.getValue(BlockStateProperties.ATTACHED);
            return !key.equals("plank") && (!key.equals("vChains") || isAttached) && (!key.equals("normalChains") || !isAttached);
        }
        else if(state.getBlock() instanceof WallBannerBlock){
            return !key.equals("pole") && !key.equals("flag");
        }
        else if(state.getBlock() instanceof BannerBlock){
            return !key.equals("flag");
        }
        else if(state.getBlock() instanceof WallSignBlock){
            return !key.equals("stick");
        }
        return true;
    }

    private void getBakedQuads(List<BakedQuad> output, ModelPart part, PoseStack poseStack, TextureAtlasSprite sprite, BlockState state){

        Vector3f normal = new Vector3f();

        part.visit(poseStack, (pose, partPath, cubeIndex, cube) -> {

            String partName = partPath.substring(partPath.lastIndexOf('/') + 1);

            if(!shouldAddModelPart(state, partName)) return;

            boolean fixBfc = shouldFixBFC(state, partName);

            Vector3f[] positions = new Vector3f[4];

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
                    
                    float u = sprite.getU(vertex.u * 16.0F);
                    float v = sprite.getV(vertex.v * 16.0F);

                    int offset = i * 8;

                    packedVertices[offset + 0] = Float.floatToRawIntBits(vec.x());
                    packedVertices[offset + 1] = Float.floatToRawIntBits(vec.y());
                    packedVertices[offset + 2] = Float.floatToRawIntBits(vec.z());

                    packedVertices[offset + 3] = -1;

                    packedVertices[offset + 4] = Float.floatToRawIntBits(u);
                    packedVertices[offset + 5] = Float.floatToRawIntBits(v);

                    packedVertices[offset + 6] = 0;
                    packedVertices[offset + 7] = 0;

                    positions[i] = vec;
                }

                if (shouldSkipQuad(polygon, positions, state, partName)) continue;

                if(isAxisAlignedRectangle(positions)){
                    FACE_BAKERY.recalculateWinding(packedVertices, dir);
                }

                BakedQuad baked = new BakedQuad(
                    packedVertices,
                    0,
                    dir,
                    sprite,
                    true
                );
                output.add(baked);

                if(fixBfc){
                    // Same geometry but with inverted winding order so they are visible from the other side of the model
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
                    0,
                    dir.getOpposite(),
                    sprite,
                    true
                    );
                    output.add(baked);
                }
            }
        });
    }

    private Direction getDirection(Vector3fc vec){
        return Direction.getNearest(vec.x(), vec.y(), vec.z());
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
        final float PLANE_EPSILON = 0.0008f;
        int faceAxis = dir.getAxis().ordinal();
        float plane = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1f : 0f;

        Vector3fc[] positions = {Backports.getPos(quad, 0), Backports.getPos(quad, 1), Backports.getPos(quad, 2), Backports.getPos(quad, 3)};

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

    private List<BakedQuad> rotateQuadCollection(List<BakedQuad> quads, PoseStack poseStack, BlockState state) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        Matrix3fc normal = pose.normal();

        Vector3f[] positions = new Vector3f[4];

        BakedQuad[] out = new BakedQuad[quads.size()];

        for (int i = 0; i < out.length; i++) {
            BakedQuad q = quads.get(i);

            int[] packedVertices = q.getVertices().clone();
            for (int v = 0; v < 4; v++) {
                Vector3f vec = new Vector3f();
                int offset = v * 8;
                vec.set(Float.intBitsToFloat(packedVertices[offset]),
                        Float.intBitsToFloat(packedVertices[offset + 1]),
                        Float.intBitsToFloat(packedVertices[offset + 2]));
                matrix.transformPosition(vec);
                packedVertices[offset]     = Float.floatToRawIntBits(vec.x);
                packedVertices[offset + 1] = Float.floatToRawIntBits(vec.y);
                packedVertices[offset + 2] = Float.floatToRawIntBits(vec.z);

                positions[v] = vec;
            }

            Vector3fc d = q.getDirection().step();
            float nx = normal.m00() * d.x() + normal.m10() * d.y() + normal.m20() * d.z();
            float ny = normal.m01() * d.x() + normal.m11() * d.y() + normal.m21() * d.z();
            float nz = normal.m02() * d.x() + normal.m12() * d.y() + normal.m22() * d.z();
            Direction dir = Direction.getNearest(nx, ny, nz);

            if(isAxisAlignedRectangle(positions)){
                FACE_BAKERY.recalculateWinding(packedVertices, dir);
            }

            out[i] = new BakedQuad(packedVertices, q.getTintIndex(), dir, q.getSprite(), q.isShade());
        }

        return List.of(out);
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
}