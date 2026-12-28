package net.elyetti.galacticraft.client.renderer;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.client.model.Tier1RocketModel;
import net.elyetti.galacticraft.entity.Tier1RocketEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

public final class Tier1RocketRenderer extends EntityRenderer<Tier1RocketEntity, Tier1RocketRenderer.RocketRenderState> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Galacticraft.MOD_ID, "textures/entity/tier1_rocket.png");
    private final Tier1RocketModel model;

    public Tier1RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new Tier1RocketModel(context.bakeLayer(Tier1RocketModel.LAYER_LOCATION));
    }

    @Override
    public RocketRenderState createRenderState() {
        return new RocketRenderState();
    }

    @Override
    public void extractRenderState(Tier1RocketEntity entity, RocketRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.rocketYaw = entity.getYRot();
    }

    @Override
    public void render(RocketRenderState state, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 1.5D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.rocketYaw));
        model.setupAnim(state);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(state, poseStack, buffer, packedLight);
    }

    public ResourceLocation getTextureLocation(Tier1RocketEntity entity) {
        return TEXTURE;
    }

    public static final class RocketRenderState extends EntityRenderState {
        public float rocketYaw;
    }
}
