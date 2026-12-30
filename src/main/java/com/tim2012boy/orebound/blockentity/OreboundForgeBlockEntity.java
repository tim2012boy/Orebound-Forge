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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

public class OreboundForgeBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int INPUT_SLOTS=4, FUEL_SLOT=4, OUTPUT_SLOT=5, SLOT_COUNT=6;
    public static final int REQUIRED_TEMPERATURE=480, MAX_TEMPERATURE=800, MAX_PROGRESS=100, UNITS_PER_ALLOY_INGOT=10;

    private final NonNullList<ItemStack> items=NonNullList.withSize(SLOT_COUNT,ItemStack.EMPTY);
    private int progress,temperature,burnTime,maxBurnTime,status;
    private boolean processing;

    private final ContainerData data=new ContainerData(){
        @Override public int get(int i){return switch(i){
            case 0->progress; case 1->temperature; case 2->burnTime;
            case 3->processing?1:0; case 4->maxBurnTime; case 5->status; default->0;
        };}
        @Override public void set(int i,int v){switch(i){
            case 0->progress=v; case 1->temperature=v; case 2->burnTime=v;
            case 3->processing=v!=0; case 4->maxBurnTime=v; case 5->status=v; default->{}
        }}
        @Override public int getCount(){return 6;}
    };

    public OreboundForgeBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.OREBOUND_FORGE.get(),pos,state);}
    public ContainerData getContainerData(){return data;}
    public boolean isProcessing(){return processing;}
    public int getStatus(){return status;}
    public boolean isFuel(ItemStack stack){return getFuelBurnTime(stack)>0;}

    public static int getFuelBurnTime(ItemStack stack){
        if(stack.is(Items.COAL)||stack.is(Items.CHARCOAL))return 1600;
        if(stack.is(Items.COAL_BLOCK))return 16000;
        if(stack.is(Items.LAVA_BUCKET))return 20000;
        if(stack.is(ModItems.EMBER_COKE.get()))return 3200;
        if(stack.is(ModItems.MAGMA_CORE.get()))return 8000;
        if(stack.is(ModItems.VOID_CHARGE.get()))return 16000;
        return 0;
    }

    public boolean startAlloying(){
        if(processing){status=5;setChanged();return false;}
        if(!items.get(OUTPUT_SLOT).isEmpty()){status=7;setChanged();return false;}
        int total=0;
        for(int i=0;i<INPUT_SLOTS;i++){
            ItemStack stack=items.get(i);
            if(stack.isEmpty())continue;
            if(!stack.is(ModTags.Items.FORGEABLE_MATERIALS)){status=2;setChanged();return false;}
            total+=stack.getCount();
        }
        if(total<UNITS_PER_ALLOY_INGOT||total%UNITS_PER_ALLOY_INGOT!=0){
            status=1;setChanged();return false;
        }
        if(temperature<REQUIRED_TEMPERATURE&&burnTime<=0&&getFuelBurnTime(items.get(FUEL_SLOT))<=0){
            status=3;setChanged();return false;
        }
        progress=0;
        processing=true;
        status=temperature<REQUIRED_TEMPERATURE?4:5;
        setChanged();
        return true;
    }

    public static void serverTick(Level level,BlockPos pos,BlockState state,OreboundForgeBlockEntity forge){
        if(forge.processing){
            if(forge.temperature<REQUIRED_TEMPERATURE){
                if(forge.burnTime<=0&&!forge.consumeFuel()){
                    forge.status=3;
                    if(level.getGameTime()%5==0)forge.setChanged();
                    forge.updateLitState(level,pos);
                    return;
                }
                forge.burnTime=Math.max(0,forge.burnTime-1);
                forge.temperature=Math.min(MAX_TEMPERATURE,forge.temperature+2);
                forge.status=4;
            }else{
                forge.progress++;
                forge.status=5;
            }
            if(forge.progress>=MAX_PROGRESS)forge.finishAlloying();
            if(level.getGameTime()%5==0)forge.setChanged();
        }else if(forge.temperature<REQUIRED_TEMPERATURE){
            if(forge.burnTime<=0&&getFuelBurnTime(forge.items.get(FUEL_SLOT))>0)forge.consumeFuel();
            if(forge.burnTime>0){
                forge.burnTime--;
                forge.temperature=Math.min(MAX_TEMPERATURE,forge.temperature+2);
                if(level.getGameTime()%5==0)forge.setChanged();
            }else if(forge.temperature>0&&level.getGameTime()%20==0){
                forge.temperature--;
                forge.setChanged();
            }
        }else if(forge.temperature>0&&level.getGameTime()%20==0){
            forge.temperature--;
            forge.setChanged();
        }
        forge.updateLitState(level,pos);
    }

    private boolean consumeFuel(){
        ItemStack fuel=items.get(FUEL_SLOT);
        int duration=getFuelBurnTime(fuel);
        if(duration<=0)return false;
        burnTime=duration;
        maxBurnTime=duration;
        if(fuel.is(Items.LAVA_BUCKET))items.set(FUEL_SLOT,new ItemStack(Items.BUCKET));
        else fuel.shrink(1);
        setChanged();
        return true;
    }

    private void updateLitState(Level level,BlockPos pos){
        BlockState current=level.getBlockState(pos);
        boolean lit=temperature>0;
        if(current.hasProperty(BlockStateProperties.LIT)&&current.getValue(BlockStateProperties.LIT)!=lit)
            level.setBlock(pos,current.setValue(BlockStateProperties.LIT,lit),3);
    }

    private void finishAlloying(){
        int total=0,dominantCount=-1;
        String dominantId="";
        ListTag composition=new ListTag();
        for(int i=0;i<INPUT_SLOTS;i++){
            ItemStack stack=items.get(i);
            if(stack.isEmpty())continue;
            total+=stack.getCount();
            String id=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
            if(stack.getCount()>dominantCount){dominantCount=stack.getCount();dominantId=id;}
            CompoundTag entry=new CompoundTag();
            entry.putString("id",id);
            entry.putInt("count",stack.getCount());
            composition.add(entry);
        }
        for(int i=0;i<composition.size();i++){
            CompoundTag entry=composition.getCompound(i);
            entry.putInt("percent",Math.round(entry.getInt("count")*100.0F/Math.max(1,total)));
        }
        ItemStack alloy=new ItemStack(ModItems.ALLOY_INGOT.get(),total/UNITS_PER_ALLOY_INGOT);
        CompoundTag tag=alloy.getOrCreateTag();
        tag.put("Materials",composition);
        tag.putString("Dominant",dominantId);
        alloy.setHoverName(Component.translatable("item.orebound.alloy_ingot"));
        items.set(OUTPUT_SLOT,alloy);
        for(int i=0;i<INPUT_SLOTS;i++)items.set(i,ItemStack.EMPTY);
        progress=0;
        processing=false;
        status=6;
        setChanged();
    }

    private void syncToClients(){
        if(level!=null&&!level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);
    }

    @Override public Component getDisplayName(){return Component.translatable("container.orebound.forge");}
    @Nullable @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){
        return new com.tim2012boy.orebound.menu.OreboundForgeMenu(id,inv,this);
    }
    @Override protected void saveAdditional(CompoundTag tag){
        super.saveAdditional(tag);ContainerHelper.saveAllItems(tag,items);
        tag.putInt("Progress",progress);tag.putInt("Temperature",temperature);
        tag.putInt("BurnTime",burnTime);tag.putInt("MaxBurnTime",maxBurnTime);
        tag.putInt("Status",status);tag.putBoolean("Processing",processing);
    }
    @Override public void load(CompoundTag tag){
        super.load(tag);ContainerHelper.loadAllItems(tag,items);
        progress=tag.getInt("Progress");temperature=tag.getInt("Temperature");
        burnTime=tag.getInt("BurnTime");maxBurnTime=tag.getInt("MaxBurnTime");
        status=tag.getInt("Status");processing=tag.getBoolean("Processing");
    }
    @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    @Override public void setChanged(){super.setChanged();syncToClients();}

    @Override public int getContainerSize(){return SLOT_COUNT;}
    @Override public boolean isEmpty(){for(ItemStack s:items)if(!s.isEmpty())return false;return true;}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public ItemStack removeItem(int slot,int amount){
        ItemStack result=ContainerHelper.removeItem(items,slot,amount);
        if(!result.isEmpty()){if(slot==OUTPUT_SLOT&&items.get(OUTPUT_SLOT).isEmpty())status=0;setChanged();}
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot){
        ItemStack result=ContainerHelper.takeItem(items,slot);
        if(slot==OUTPUT_SLOT)status=0;
        return result;
    }
    @Override public void setItem(int slot,ItemStack stack){
        items.set(slot,stack);
        if(stack.getCount()>getMaxStackSize())stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public int getMaxStackSize(){return 64;}
    @Override public boolean canPlaceItem(int slot,ItemStack stack){
        if(slot>=0&&slot<INPUT_SLOTS)return !processing&&stack.is(ModTags.Items.FORGEABLE_MATERIALS);
        if(slot==FUEL_SLOT)return isFuel(stack);
        return false;
    }
    @Override public boolean stillValid(Player player){
        return level!=null&&!isRemoved()&&player.distanceToSqr(worldPosition.getX()+0.5D,worldPosition.getY()+0.5D,worldPosition.getZ()+0.5D)<=64.0D;
    }
    @Override public void startOpen(Player player){}
    @Override public void stopOpen(Player player){}
    @Override public void clearContent(){for(int i=0;i<items.size();i++)items.set(i,ItemStack.EMPTY);setChanged();}
}
