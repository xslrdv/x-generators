package com.xslrdv.xgenerators.registry;

import com.xslrdv.xgenerators.XGenerators;

import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(XGenerators.MODID);
 
    public static final DeferredItem<BlockItem> HEAT_GENERATOR = ITEMS.registerSimpleBlockItem(
        "heat_generator",
        ModBlocks.HEAT_GENERATOR
    );

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
