package br.tonymansao;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TonyMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Cliente {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(TonyMod.TONY.get(), TonyRenderer::new);
    }

    @SubscribeEvent
    public static void camadas(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(MonstroModel.CAMADA, MonstroModel::criar);
    }
}
