package com.tim2012boy.orebound.client;

import com.tim2012boy.orebound.Orebound;
import com.tim2012boy.orebound.client.screen.OreboundForgeScreen;
import com.tim2012boy.orebound.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Orebound.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class OreboundClientEvents {
    private OreboundClientEvents() {}
    @SubscribeEvent public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.OREBOUND_FORGE.get(), OreboundForgeScreen::new));
    }
}
