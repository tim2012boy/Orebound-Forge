package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import com.tim2012boy.orebound.block.OreboundForgeBlock;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Orebound.MOD_ID);

    public static final RegistryObject<Block> OREBOUND_FORGE = BLOCKS.register("orebound_forge",
            () -> new OreboundForgeBlock(Block.Properties.of().strength(3.5F).requiresCorrectToolForDrops()));

    public static final Map<String, RegistryObject<Block>> ORE_BLOCKS = new LinkedHashMap<>();

    static {
        for (String id : new String[] {
            "tin","nickel","silver","cobalt","titanium","chromium","tungsten","platinum","bismuth","vanadium",
            "emberite","cinderium","basaltium","brimstone","hellsteel","magma_crystal","ashen_silver",
            "mithril","adamantite","orichalcum","starsteel","aetherium","voidstone","dragonite"
        }) {
            ORE_BLOCKS.put(id, BLOCKS.register(id + "_ore",
                    () -> new Block(Block.Properties.of().strength(3.0F, 4.0F))));
        }
    }

    private ModBlocks() {}
}
