package com.tim2012boy.orebound;

import com.tim2012boy.orebound.registry.*;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Orebound.MOD_ID)
public final class Orebound {
    public static final String MOD_ID = "orebound";

    public Orebound() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITY_TYPES.register(bus);
        ModMenus.MENUS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        bus.addListener(Orebound::addCreativeItems);
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.OREBOUND_FORGE.get());
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            ModItems.ORE_BLOCK_ITEMS.values().forEach(item -> event.accept(item.get()));
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.ALLOY_INGOT.get());
            event.accept(ModItems.EMBER_COKE.get());
            event.accept(ModItems.MAGMA_CORE.get());
            event.accept(ModItems.VOID_CHARGE.get());
            ModItems.MATERIAL_INGOTS.values().forEach(item -> event.accept(item.get()));
        }
    }
}
