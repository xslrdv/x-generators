package com.xslrdv.xgenerators.registry;

import com.xslrdv.xgenerators.XGenerators;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, XGenerators.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> XGENERATORS_TAB =
            CREATIVE_MODE_TABS.register("xgenerators_tab", ModCreativeTabs::createMainTab);

    private static CreativeModeTab createMainTab() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.xgenerators"))
                .icon(() -> new ItemStack(ModItems.HEAT_GENERATOR.get()))
                .displayItems((parameters, output) -> {
                    output.accept(ModItems.HEAT_GENERATOR.get());
                })
                .build();
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}