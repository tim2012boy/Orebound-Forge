package com.tim2012boy.orebound.item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.function.Supplier;
public final class OreboundTier implements Tier {
 private final int uses,level,enchant; private final float speed,damage; private final Supplier<Ingredient> repair;
 public OreboundTier(int u,float s,float d,int l,int e,Supplier<Ingredient> r){uses=u;speed=s;damage=d;level=l;enchant=e;repair=r;}
 public int getUses(){return uses;} public float getSpeed(){return speed;} public float getAttackDamageBonus(){return damage;} public int getLevel(){return level;} public int getEnchantmentValue(){return enchant;} public Ingredient getRepairIngredient(){return repair.get();}
}