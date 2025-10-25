package net.kaupenjoe.tutorialmod.render;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterEntitySpectatorShadersEvent;
@EventBusSubscriber(value=Dist.CLIENT)
public class shader {
    @SubscribeEvent
    public static void registerSpectatorShaders(RegisterEntitySpectatorShadersEvent event) {
        event.register(EntityType.FOX, ResourceLocation.withDefaultNamespace("pestis.json"));
        System.out.println("spectator shader: pestis.json");
    }
}
