package com.tim2012boy.orebound.registry;
import com.tim2012boy.orebound.Orebound; import com.tim2012boy.orebound.item.*; import java.util.*;
import net.minecraft.world.item.*; import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.*;
public final class ModItems {
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,Orebound.MOD_ID);
 public static final RegistryObject<Item> OREBOUND_FORGE=ITEMS.register("orebound_forge",()->new BlockItem(ModBlocks.OREBOUND_FORGE.get(),new Item.Properties()));
 public static final RegistryObject<Item> ALLOY_INGOT=ITEMS.register("alloy_ingot",()->new AlloyIngotItem(new Item.Properties().stacksTo(64)));
 public static final RegistryObject<Item> EMBER_COKE=ITEMS.register("ember_coke",()->new AnimatedMaterialItem(new Item.Properties()));
 public static final RegistryObject<Item> MAGMA_CORE=ITEMS.register("magma_core",()->new AnimatedMaterialItem(new Item.Properties()));
 public static final RegistryObject<Item> VOID_CHARGE=ITEMS.register("void_charge",()->new AnimatedMaterialItem(new Item.Properties()));
 public static final Map<String,RegistryObject<Item>> MATERIAL_INGOTS=new LinkedHashMap<>(),ORE_BLOCK_ITEMS=new LinkedHashMap<>(),FORGED_TOOLS=new LinkedHashMap<>();
 static { String[] ids=new String[]{"tin","nickel","silver","cobalt","titanium","chromium","tungsten","platinum","bismuth","vanadium","emberite","cinderium","basaltium","brimstone","hellsteel","magma_crystal","ashen_silver","mithril","adamantite","orichalcum","starsteel","aetherium","voidstone","dragonite"}; int n=0;
 for(String id:ids) MATERIAL_INGOTS.put(id,ITEMS.register(id+"_ingot",()->new AnimatedMaterialItem(new Item.Properties())));
 ModBlocks.ORE_BLOCKS.forEach((id,b)->ORE_BLOCK_ITEMS.put(id,ITEMS.register(id+"_ore",()->new BlockItem(b.get(),new Item.Properties()))));
 for(String id:ids){ final int k=n++; OreboundTier t=new OreboundTier(180+k*45,4+k*.22f,1+k*.18f,1+k/5,8+k,()->Ingredient.of(MATERIAL_INGOTS.get(id).get()));
 tool(id+"_sword",()->new SwordItem(t,3+k/5,-2.4f,new Item.Properties())); tool(id+"_pickaxe",()->new PickaxeItem(t,1+k/8,-2.8f,new Item.Properties())); tool(id+"_axe",()->new AxeItem(t,5+k/5,-3f,new Item.Properties())); tool(id+"_shovel",()->new ShovelItem(t,1.5f,-3f,new Item.Properties())); tool(id+"_hoe",()->new HoeItem(t,-2+k/12,-1f,new Item.Properties())); } }
 private static void tool(String id,java.util.function.Supplier<Item> s){FORGED_TOOLS.put(id,ITEMS.register(id,s));} private ModItems(){}
}