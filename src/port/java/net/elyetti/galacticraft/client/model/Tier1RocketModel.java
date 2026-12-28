package net.elyetti.galacticraft.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.elyetti.galacticraft.Galacticraft;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

public final class Tier1RocketModel extends EntityModel<EntityRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Galacticraft.MOD_ID, "tier1_rocket"), "main");
    private final ModelPart root;

    public Tier1RocketModel(ModelPart root) {
        super(root);
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -9, -4, 8, 18, 8), PartPose.ZERO);
        root.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 26)
                .addBox(-3, -14, -3, 6, 5, 6), PartPose.ZERO);
        root.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(28, 0)
                .addBox(-7, 4, -1, 3, 6, 2), PartPose.ZERO);
        root.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(28, 0)
                .addBox(4, 4, -1, 3, 6, 2), PartPose.ZERO);
        root.addOrReplaceChild("nozzle", CubeListBuilder.create().texOffs(28, 10)
                .addBox(-2, 8, -2, 4, 3, 4), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        root.yRot = 0.0F;
    }
}
