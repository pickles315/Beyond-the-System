package com.beyondthesystem.client;
import com.beyondthesystem.entity.ObserverEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
public final class ObserverModel extends EntityModel<ObserverEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("beyondthesystem","observer"),"main");
    private final ModelPart root, head, body, rightArm, leftArm, rightLeg, leftLeg;
    public ObserverModel(ModelPart root) {
        this.root=root;
        head=root.getChild("head"); body=root.getChild("body"); rightArm=root.getChild("right_arm");
        leftArm=root.getChild("left_arm"); rightLeg=root.getChild("right_leg"); leftLeg=root.getChild("left_leg");
    }
    public static LayerDefinition createLayer() {
        MeshDefinition mesh=new MeshDefinition(); PartDefinition root=mesh.getRoot();
        root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-4,-8,-4,8,8,8),PartPose.ZERO);
        root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(16,16).addBox(-4,0,-2,8,12,4),PartPose.ZERO);
        root.addOrReplaceChild("right_arm",CubeListBuilder.create().texOffs(40,16).addBox(-3,-2,-2,4,12,4),PartPose.offset(-5,2,0));
        root.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(32,48).addBox(-1,-2,-2,4,12,4),PartPose.offset(5,2,0));
        root.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(0,16).addBox(-2,0,-2,4,12,4),PartPose.offset(-2,12,0));
        root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(16,48).addBox(-2,0,-2,4,12,4),PartPose.offset(2,12,0));
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                                         com.mojang.blaze3d.vertex.VertexConsumer consumer,
                                         int packedLight,int packedOverlay,int packedColor) {
        root.render(poseStack,consumer,packedLight,packedOverlay,packedColor);
    }
    @Override public void setupAnim(ObserverEntity entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch) {
        head.yRot=netHeadYaw*Mth.DEG_TO_RAD; head.xRot=headPitch*Mth.DEG_TO_RAD;
        body.yRot=rightArm.xRot=leftArm.xRot=rightLeg.xRot=leftLeg.xRot=0.0F;
    }
}