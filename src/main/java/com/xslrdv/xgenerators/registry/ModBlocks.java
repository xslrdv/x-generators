package com.xslrdv.xgenerators.registry;

import com.xslrdv.xgenerators.XGenerators;
import com.xslrdv.xgenerators.block.HeatGeneratorBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(XGenerators.MODID);

    public static final DeferredBlock<Block> HEAT_GENERATOR = BLOCKS.registerBlock(
            "heat_generator",
            props -> new HeatGeneratorBlock(props
                .strength(3.5f, 6f)
                .sound(SoundType.IRON)
                .noOcclusion())
        );

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
