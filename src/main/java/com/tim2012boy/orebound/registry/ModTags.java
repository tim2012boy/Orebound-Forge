package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final class Items {
        public static final TagKey<Item> FORGEABLE_MATERIALS =
                TagKey.create(Registries.ITEM, new ResourceLocation(Orebound.MOD_ID, "forgeable_materials"));
        private Items() {}
    }
    private ModTags() {}
}
