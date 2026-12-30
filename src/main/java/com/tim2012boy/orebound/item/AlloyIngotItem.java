package com.tim2012boy.orebound.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class AlloyIngotItem extends Item {
    public AlloyIngotItem(Properties properties) { super(properties); }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("Materials", Tag.TAG_LIST)) {
            tooltip.add(Component.translatable("tooltip.orebound.unprocessed_alloy").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(Component.translatable("tooltip.orebound.alloy_composition").withStyle(ChatFormatting.GOLD));
        ListTag materials = tag.getList("Materials", Tag.TAG_COMPOUND);
        for (int i = 0; i < materials.size(); i++) {
            CompoundTag m = materials.getCompound(i);
            String id = m.getString("id");
            String shortName = id.substring(id.indexOf(':') + 1).replace("_ingot", "").replace('_', ' ');
            tooltip.add(Component.literal(shortName + " — " + m.getInt("percent") + "%").withStyle(ChatFormatting.GRAY));
        }
        if (tag.contains("Dominant")) tooltip.add(Component.translatable("tooltip.orebound.dominant", tag.getString("Dominant"))
                .withStyle(ChatFormatting.AQUA));
    }
}
