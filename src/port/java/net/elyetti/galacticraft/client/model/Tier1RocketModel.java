package net.elyetti.galacticraft.client.model;

import net.elyetti.galacticraft.Galacticraft;
import net.elyetti.galacticraft.entity.Tier1RocketEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;

public final class Tier1RocketModel extends EntityModel<Tier1RocketEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "tier1_rocket"), "main");

    private final ModelPart root;

    public Tier1RocketModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -9.0F, -4.0F, 8.0F, 18.0F, 8.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(0, 26)
                        .addBox(-3.0F, -14.0F, -3.0F, 6.0F, 5.0F, 6.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("fin_left",
                CubeListBuilder.create().texOffs(28, 0)
                        .addBox(-7.0F, 4.0F, -1.0F, 3.0F, 6.0F, 2.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("fin_right",
                CubeListBuilder.create().texOffs(28, 0)
                        .addBox(4.0F, 4.0F, -1.0F, 3.0F, 6.0F, 2.0F),
                PartPose.ZERO);
        root.addOrReplaceChild("nozzle",
                CubeListBuilder.create().texOffs(28, 10)
                        .addBox(-2.0F, 8.0F, -2.0F, 4.0F, 3.0F, 4.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Tier1RocketEntity entity) {
        root.yRot = (float) Math.toRadians(-entity.getYRot());
        root.xRot = 0.0F;
        root.zRot = 0.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer,
                               int packedLight, int packedOverlay, int packedColor) {
        root.render(poseStack, vertexConsumer, packedLight, packedOverlay, packedColor);
    }
}
