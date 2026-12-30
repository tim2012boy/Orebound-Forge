package com.tim2012boy.orebound.registry;

import com.tim2012boy.orebound.Orebound;
import com.tim2012boy.orebound.menu.OreboundForgeMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.*;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Orebound.MOD_ID);
    public static final RegistryObject<MenuType<OreboundForgeMenu>> OREBOUND_FORGE =
            MENUS.register("orebound_forge", () -> IForgeMenuType.create(OreboundForgeMenu::new));
    private ModMenus() {}
}
