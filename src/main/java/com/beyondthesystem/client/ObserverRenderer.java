package com.beyondthesystem.client;
import com.beyondthesystem.entity.ObserverEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
public final class ObserverRenderer extends EntityRenderer<ObserverEntity> {
    private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath("beyondthesystem","textures/entity/observer.png");
    private final ObserverModel model;
    public ObserverRenderer(EntityRendererProvider.Context context) { super(context); model=new ObserverModel(context.bakeLayer(ObserverModel.LAYER)); shadowRadius=0.0F; }
    @Override public void render(ObserverEntity entity,float yaw,float partialTick,PoseStack poseStack,MultiBufferSource buffer,int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0, 1.5, 0.0);
        VertexConsumer consumer=buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity)));
        model.setupAnim(entity,0,0,entity.tickCount+partialTick,0,0);
        model.renderToBuffer(poseStack,consumer,packedLight,OverlayTexture.NO_OVERLAY,0xFF000000);
        poseStack.popPose();
        super.render(entity,yaw,partialTick,poseStack,buffer,packedLight);
    }
    @Override public ResourceLocation getTextureLocation(ObserverEntity entity) { return TEXTURE; }
}