package com.xslrdv.xgenerators.registry;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ModCapabilities {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModCapabilities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.Energy.BLOCK,
            ModBlockEntities.HEAT_GENERATOR.get(),
            (be, side) -> be.getEnergyHandlerForSide(side)
        );

        event.registerBlockEntity(
            Capabilities.Fluid.BLOCK,
            ModBlockEntities.HEAT_GENERATOR.get(),
            (be, side) -> be.getFluidHandlerForSide(side)
        );

        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.HEAT_GENERATOR.get(),
            (be, side) -> be.getItemCapHandler(side)
        );
    }
}
