package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import com.tim2012boy.orebound.block.OreboundForgeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.*;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Orebound.MOD_ID);
    public static final RegistryObject<Block> OREBOUND_FORGE = BLOCKS.register("orebound_forge",
            () -> new OreboundForgeBlock(Block.Properties.of().strength(3.5F).requiresCorrectToolForDrops()));
    private ModBlocks() {}
}
