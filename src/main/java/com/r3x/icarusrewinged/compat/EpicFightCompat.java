package com.r3x.icarusrewinged.compat;

import dev.cammiescorner.icarus.client.renderers.WingsLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;

@OnlyIn(Dist.CLIENT)
public final class EpicFightCompat {

    private EpicFightCompat() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.<PatchedRenderersEvent.Modify>addListener(event -> {
            if (event.get(EntityType.PLAYER) instanceof PatchedLivingEntityRenderer patchedRenderer) {
                patchedRenderer.addPatchedLayerAlways(WingsLayer.class, new PatchedWingsLayer<>());
            }
        });
    }
}
