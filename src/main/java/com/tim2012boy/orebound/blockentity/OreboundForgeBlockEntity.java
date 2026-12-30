package com.tim2012boy.orebound.blockentity;

import com.tim2012boy.orebound.registry.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class OreboundForgeBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int INPUT_SLOTS = 4, FUEL_SLOT = 4, OUTPUT_SLOT = 5, SLOT_COUNT = 6;
    public static final int REQUIRED_TEMPERATURE = 480, MAX_TEMPERATURE = 800, MAX_PROGRESS = 100, UNITS_PER_ALLOY_INGOT = 10;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int progress, temperature, burnTime, maxBurnTime;
    private boolean processing;

    private final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) {
                case 0 -> progress; case 1 -> temperature; case 2 -> burnTime;
                case 3 -> processing ? 1 : 0; case 4 -> maxBurnTime; default -> 0;
            };
        }
        @Override public void set(int i, int value) {
            switch (i) {
                case 0 -> progress = value; case 1 -> temperature = value; case 2 -> burnTime = value;
                case 3 -> processing = value != 0; case 4 -> maxBurnTime = value; default -> {}
            }
        }
        @Override public int getCount() { return 5; }
    };

    public OreboundForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OREBOUND_FORGE.get(), pos, state);
    }
    public ContainerData getContainerData() { return data; }
    public boolean isProcessing() { return processing; }
    public boolean isFuel(ItemStack stack) { return getFuelBurnTime(stack) > 0; }

    public static int getFuelBurnTime(ItemStack stack) {
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        if (stack.is(Items.COAL_BLOCK)) return 16000;
        if (stack.is(Items.LAVA_BUCKET)) return 20000;
        if (stack.is(ModItems.EMBER_COKE.get())) return 3200;
        if (stack.is(ModItems.MAGMA_CORE.get())) return 8000;
        if (stack.is(ModItems.VOID_CHARGE.get())) return 16000;
        return 0;
    }

    public boolean startAlloying() {
        if (processing || !items.get(OUTPUT_SLOT).isEmpty()) return false;
        int total = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            if (!stack.is(ModTags.Items.FORGEABLE_MATERIALS)) return false;
            total += stack.getCount();
        }
        if (total < UNITS_PER_ALLOY_INGOT || total % UNITS_PER_ALLOY_INGOT != 0) return false;
        if (temperature < REQUIRED_TEMPERATURE && burnTime <= 0 && getFuelBurnTime(items.get(FUEL_SLOT)) <= 0) return false;
        progress = 0;
        processing = true;
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OreboundForgeBlockEntity forge) {
        if (forge.processing) {
            if (forge.temperature < REQUIRED_TEMPERATURE) {
                if (forge.burnTime <= 0 && !forge.consumeFuel()) {
                    if (level.getGameTime() % 10 == 0) forge.syncToClients();
                    return;
                }
                forge.burnTime = Math.max(0, forge.burnTime - 1);
                forge.temperature = Math.min(MAX_TEMPERATURE, forge.temperature + 2);
            } else {
                forge.progress++;
            }
            if (forge.progress >= MAX_PROGRESS) forge.finishAlloying();
            if (level.getGameTime() % 5 == 0) forge.setChanged();
        } else if (forge.temperature > 0 && level.getGameTime() % 2 == 0) {
            forge.temperature--;
            if (level.getGameTime() % 10 == 0) forge.setChanged();
        }
        forge.updateLitState(level, pos);
    }

    private void updateLitState(Level level, BlockPos pos) {
        BlockState current = level.getBlockState(pos);
        boolean shouldBeLit = temperature > 0;
        if (current.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                && current.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) != shouldBeLit) {
            level.setBlock(pos, current.setValue(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, shouldBeLit), 3);
        }
    }

    private boolean consumeFuel() {
        ItemStack fuel = items.get(FUEL_SLOT);
        int duration = getFuelBurnTime(fuel);
        if (duration <= 0) return false;
        burnTime = duration;
        maxBurnTime = duration;
        if (fuel.is(Items.LAVA_BUCKET)) items.set(FUEL_SLOT, new ItemStack(Items.BUCKET));
        else fuel.shrink(1);
        setChanged();
        return true;
    }

    private void finishAlloying() {
        int total = 0, dominantCount = -1;
        String dominantId = "";
        ListTag composition = new ListTag();
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            total += stack.getCount();
            String itemId = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
            if (stack.getCount() > dominantCount) { dominantCount = stack.getCount(); dominantId = itemId; }
            CompoundTag entry = new CompoundTag();
            entry.putString("id", itemId);
            entry.putInt("count", stack.getCount());
            composition.add(entry);
        }
        for (int i = 0; i < composition.size(); i++) {
            CompoundTag entry = composition.getCompound(i);
            entry.putInt("percent", Math.round(entry.getInt("count") * 100.0F / Math.max(1, total)));
        }
        ItemStack alloy = new ItemStack(ModItems.ALLOY_INGOT.get(), total / UNITS_PER_ALLOY_INGOT);
        CompoundTag tag = alloy.getOrCreateTag();
        tag.put("Materials", composition);
        tag.putString("Dominant", dominantId);
        alloy.setHoverName(Component.literal("Сплав Orebound"));
        items.set(OUTPUT_SLOT, alloy);
        for (int i = 0; i < INPUT_SLOTS; i++) items.set(i, ItemStack.EMPTY);
        progress = 0;
        processing = false;
        setChanged();
    }

    private void syncToClients() {
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public Component getDisplayName() { return Component.translatable("container.orebound.forge"); }
    @Nullable
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new com.tim2012boy.orebound.menu.OreboundForgeMenu(id, inventory, this);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("Progress", progress); tag.putInt("Temperature", temperature);
        tag.putInt("BurnTime", burnTime); tag.putInt("MaxBurnTime", maxBurnTime);
        tag.putBoolean("Processing", processing);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, items);
        progress = tag.getInt("Progress"); temperature = tag.getInt("Temperature");
        burnTime = tag.getInt("BurnTime"); maxBurnTime = tag.getInt("MaxBurnTime");
        processing = tag.getBoolean("Processing");
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Nullable
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void setChanged() { super.setChanged(); syncToClients(); }

    @Override public int getContainerSize() { return SLOT_COUNT; }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public int getMaxStackSize() { return 64; }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < INPUT_SLOTS) return !processing && stack.is(ModTags.Items.FORGEABLE_MATERIALS);
        if (slot == FUEL_SLOT) return isFuel(stack);
        return false;
    }
    @Override public boolean stillValid(Player player) {
        return level != null && !isRemoved() && player.distanceToSqr(
                worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }
    @Override public void startOpen(Player player) {}
    @Override public void stopOpen(Player player) {}
    @Override public void clearContent() {
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
        setChanged();
    }
}
