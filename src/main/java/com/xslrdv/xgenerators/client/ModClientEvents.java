package com.xslrdv.xgenerators.client;

import com.xslrdv.xgenerators.client.screen.HeatGeneratorScreen;
import com.xslrdv.xgenerators.XGenerators;
import com.xslrdv.xgenerators.block.entity.HeatGeneratorBlockEntity;
import com.xslrdv.xgenerators.registry.ModBlocks;
import com.xslrdv.xgenerators.registry.ModDataComponents;
import com.xslrdv.xgenerators.registry.ModMenus;
import com.xslrdv.xgenerators.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.minecraft.network.chat.Component;

@EventBusSubscriber(modid = XGenerators.MODID, value = Dist.CLIENT)
public class ModClientEvents {

 @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModBlocks.HEAT_GENERATOR.get().asItem())) {
            event.getToolTip().add(
                Component.translatable("tooltip.xgenerators.heat_generator").withStyle(ChatFormatting.GRAY)
            );

            Integer storedEnergy = event.getItemStack().get(ModDataComponents.STORED_ENERGY.get());
            if (storedEnergy != null && storedEnergy > 0) {
                event.getToolTip().add(
                    Component.translatable(
                        "tooltip.xgenerators.heat_generator.stored_energy",
                        AmountFormatter.format(storedEnergy),
                        AmountFormatter.format(HeatGeneratorBlockEntity.ENERGY_CAPACITY)
                    ).withStyle(ChatFormatting.RED)
                );
            }

            SimpleFluidContent storedFluid = event.getItemStack().get(ModDataComponents.STORED_FLUID.get());
            if (storedFluid != null && !storedFluid.isEmpty()) {
                FluidStack fluid = storedFluid.copy();
                event.getToolTip().add(
                    Component.translatable(
                        "tooltip.xgenerators.heat_generator.stored_fluid",
                        fluid.getHoverName(),
                        AmountFormatter.format(fluid.getAmount()),
                        AmountFormatter.format(HeatGeneratorBlockEntity.LAVA_CAPACITY)
                    ).withStyle(ChatFormatting.GOLD)
                );
            }
        }
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.HEAT_GENERATOR.get(), HeatGeneratorScreen::new);
    }
}
