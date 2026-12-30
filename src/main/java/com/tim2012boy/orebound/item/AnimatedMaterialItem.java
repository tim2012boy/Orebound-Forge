package com.tim2012boy.orebound.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Gives Orebound materials a subtle animated enchantment-style shimmer in inventory and in hand.
 */
public class AnimatedMaterialItem extends Item {
    public AnimatedMaterialItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
