package com.xslrdv.xgenerators.registry;

import com.xslrdv.xgenerators.XGenerators;
import com.xslrdv.xgenerators.block.entity.HeatGeneratorBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, XGenerators.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatGeneratorBlockEntity>> HEAT_GENERATOR =
        BLOCK_ENTITIES.register("heat_generator",
            () -> new BlockEntityType<>(HeatGeneratorBlockEntity::new, ModBlocks.HEAT_GENERATOR.get()));


    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
