package com.xslrdv.xgenerators.registry;

import com.xslrdv.xgenerators.XGenerators;
import com.xslrdv.xgenerators.menu.HeatGeneratorMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, XGenerators.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<HeatGeneratorMenu>> HEAT_GENERATOR =
        MENUS.register("heat_generator", () -> IMenuTypeExtension.create(HeatGeneratorMenu::new));


    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
