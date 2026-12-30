package com.tim2012boy.orebound.menu;

import com.tim2012boy.orebound.blockentity.OreboundForgeBlockEntity;
import com.tim2012boy.orebound.registry.ModMenus;
import com.tim2012boy.orebound.registry.ModTags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class OreboundForgeMenu extends AbstractContainerMenu {
    private final OreboundForgeBlockEntity forge;
    private final ContainerData data;

    public OreboundForgeMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, getForge(inventory, buffer));
    }
    public OreboundForgeMenu(int id, Inventory inventory, OreboundForgeBlockEntity forge) {
        super(ModMenus.OREBOUND_FORGE.get(), id);
        this.forge = forge;
        this.data = forge.getContainerData();
        checkContainerSize(forge, OreboundForgeBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, 5);

        for (int i = 0; i < OreboundForgeBlockEntity.INPUT_SLOTS; i++) {
            addSlot(new Slot(forge, i, 30 + i * 18, 48) {
                @Override public boolean mayPlace(ItemStack stack) {
                    return !OreboundForgeMenu.this.forge.isProcessing() && stack.is(ModTags.Items.FORGEABLE_MATERIALS);
                }
                @Override public boolean mayPickup(Player player) { return !OreboundForgeMenu.this.forge.isProcessing(); }
            });
        }
        addSlot(new Slot(forge, OreboundForgeBlockEntity.FUEL_SLOT, 48, 91) {
            @Override public boolean mayPlace(ItemStack stack) { return OreboundForgeMenu.this.forge.isFuel(stack); }
            @Override public boolean mayPickup(Player player) { return !OreboundForgeMenu.this.forge.isProcessing(); }
        });
        addSlot(new Slot(forge, OreboundForgeBlockEntity.OUTPUT_SLOT, 132, 57) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 8 + col * 18, 198));

        addDataSlots(data);
    }
    private static OreboundForgeBlockEntity getForge(Inventory inv, FriendlyByteBuf buffer) {
        var pos = buffer.readBlockPos();
        if (inv.player.level().getBlockEntity(pos) instanceof OreboundForgeBlockEntity forge) return forge;
        throw new IllegalStateException("Orebound Forge block entity missing at " + pos);
    }
    @Override public boolean clickMenuButton(Player player, int id) {
        return id == 0 && !player.level().isClientSide && forge.startAlloying();
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return empty;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index == OreboundForgeBlockEntity.OUTPUT_SLOT) {
            if (!moveItemStackTo(source, 6, 42, true)) return empty;
            slot.onQuickCraft(source, copy);
        } else if (index < 6) {
            if (!moveItemStackTo(source, 6, 42, false)) return empty;
        } else if (source.is(ModTags.Items.FORGEABLE_MATERIALS)) {
            if (!moveItemStackTo(source, 0, 4, false)) return empty;
        } else if (forge.isFuel(source)) {
            if (!moveItemStackTo(source, 4, 5, false)) return empty;
        } else if (index < 33) {
            if (!moveItemStackTo(source, 33, 42, false)) return empty;
        } else if (!moveItemStackTo(source, 6, 33, false)) return empty;
        if (source.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if (source.getCount() == copy.getCount()) return empty;
        slot.onTake(player, source);
        return copy;
    }
    @Override public boolean stillValid(Player player) { return forge.stillValid(player); }
    public int getProgress() { return data.get(0); }
    public int getTemperature() { return data.get(1); }
    public boolean isProcessing() { return data.get(3) != 0; }
}
