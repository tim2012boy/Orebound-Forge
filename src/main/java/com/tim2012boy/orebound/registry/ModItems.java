package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import com.tim2012boy.orebound.item.AlloyIngotItem;
import com.tim2012boy.orebound.item.AnimatedMaterialItem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Orebound.MOD_ID);

    public static final RegistryObject<Item> OREBOUND_FORGE = ITEMS.register("orebound_forge",
            () -> new BlockItem(ModBlocks.OREBOUND_FORGE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ALLOY_INGOT = ITEMS.register("alloy_ingot",
            () -> new AlloyIngotItem(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> EMBER_COKE = ITEMS.register("ember_coke",
            () -> new AnimatedMaterialItem(new Item.Properties()));
    public static final RegistryObject<Item> MAGMA_CORE = ITEMS.register("magma_core",
            () -> new AnimatedMaterialItem(new Item.Properties()));
    public static final RegistryObject<Item> VOID_CHARGE = ITEMS.register("void_charge",
            () -> new AnimatedMaterialItem(new Item.Properties()));

    public static final Map<String, RegistryObject<Item>> MATERIAL_INGOTS = new LinkedHashMap<>();
    public static final Map<String, RegistryObject<Item>> ORE_BLOCK_ITEMS = new LinkedHashMap<>();

    static {
        for (String id : new String[] {
            "tin","nickel","silver","cobalt","titanium","chromium","tungsten","platinum","bismuth","vanadium",
            "emberite","cinderium","basaltium","brimstone","hellsteel","magma_crystal","ashen_silver",
            "mithril","adamantite","orichalcum","starsteel","aetherium","voidstone","dragonite"
        }) {
            MATERIAL_INGOTS.put(id, ITEMS.register(id + "_ingot",
                    () -> new AnimatedMaterialItem(new Item.Properties())));
        }

        ModBlocks.ORE_BLOCKS.forEach((id, block) -> ORE_BLOCK_ITEMS.put(id,
                ITEMS.register(id + "_ore", () -> new BlockItem(block.get(), new Item.Properties()))));
    }

    private ModItems() {}
}
