package net.elyetti.galacticraft.client.renderer;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.client.model.Tier1RocketModel;
import net.elyetti.galacticraft.entity.Tier1RocketEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

public final class Tier1RocketRenderer extends EntityRenderer<Tier1RocketEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Galacticraft.MOD_ID, "textures/entity/tier1_rocket.png");
    private final Tier1RocketModel model;

    public Tier1RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new Tier1RocketModel(context.bakeLayer(Tier1RocketModel.LAYER_LOCATION));
    }

    @Override
    public void render(Tier1RocketEntity entity, float entityYaw, float partialTick,
                       com.mojang.blaze3d.vertex.PoseStack poseStack,
                       net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 1.5D, 0.0D);
        model.setupAnim(entity);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Tier1RocketEntity entity) {
        return TEXTURE;
    }
}
