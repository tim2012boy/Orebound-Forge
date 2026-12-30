package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Orebound.MOD_ID);

    public static final RegistryObject<CreativeModeTab> OREBOUND =
            TABS.register("orebound", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.orebound"))
                    .icon(() -> new ItemStack(ModItems.OREBOUND_FORGE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.OREBOUND_FORGE.get());
                        ModItems.ORE_BLOCK_ITEMS.values().forEach(item -> output.accept(item.get()));
                        ModItems.MATERIAL_INGOTS.values().forEach(item -> output.accept(item.get()));
                        output.accept(ModItems.ALLOY_INGOT.get());
                        output.accept(ModItems.EMBER_COKE.get());
                        output.accept(ModItems.MAGMA_CORE.get());
                        output.accept(ModItems.VOID_CHARGE.get());
                    }).build());

    private ModCreativeTabs() {}
}
