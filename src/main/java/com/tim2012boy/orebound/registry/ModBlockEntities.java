package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import com.tim2012boy.orebound.blockentity.OreboundForgeBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.*;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Orebound.MOD_ID);
    public static final RegistryObject<BlockEntityType<OreboundForgeBlockEntity>> OREBOUND_FORGE =
            BLOCK_ENTITY_TYPES.register("orebound_forge", () ->
                    BlockEntityType.Builder.of(OreboundForgeBlockEntity::new, ModBlocks.OREBOUND_FORGE.get()).build(null));
    private ModBlockEntities() {}
}
