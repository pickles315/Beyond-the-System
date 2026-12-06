package com.beyondthesystem.client;
import com.beyondthesystem.BeyondTheSystem;
import com.beyondthesystem.entity.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
@EventBusSubscriber(modid=BeyondTheSystem.MOD_ID,value=Dist.CLIENT)
public final class ObserverClientEvents {
    private ObserverClientEvents() {}
    @SubscribeEvent public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ObserverModel.LAYER,ObserverModel::createLayer);
    }
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.OBSERVER.get(),ObserverRenderer::new);
    }
}