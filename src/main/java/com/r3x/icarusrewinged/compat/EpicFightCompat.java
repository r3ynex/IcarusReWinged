package com.r3x.icarusrewinged.compat;

import dev.cammiescorner.icarus.client.renderers.WingsLayer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;

public final class EpicFightCompat {

    private EpicFightCompat() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register() {
        EpicFightClientEventHooks.Registry.MODIFY_PATCHED_ENTITY.registerEvent(event -> {
            if (event.get(EntityType.PLAYER) instanceof PatchedLivingEntityRenderer patchedRenderer) {
                patchedRenderer.addPatchedLayerAlways(WingsLayer.class, new PatchedWingsLayer<>());
            }
        });
    }
}
