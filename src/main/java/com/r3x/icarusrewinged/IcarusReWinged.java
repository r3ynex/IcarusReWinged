package com.r3x.icarusrewinged;

import com.r3x.icarusrewinged.compat.EpicFightCompat;
import com.r3x.icarusrewinged.registry.IcarusReItems;
import com.r3x.icarusrewinged.registry.IcarusReTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("icarusrewinged")
public class IcarusReWinged {

    public IcarusReWinged(IEventBus modEventBus) {

        IcarusReItems.ITEMS.register(modEventBus);
        IcarusReTabs.register(modEventBus);

        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("epicfight")) {
            EpicFightCompat.register();
        }
    }
}
