package com.xslrdv.xgenerators.block.entity;

import com.xslrdv.xgenerators.block.HeatGeneratorBlock;
import com.xslrdv.xgenerators.menu.HeatGeneratorMenu;
import com.xslrdv.xgenerators.registry.ModBlockEntities;
import com.xslrdv.xgenerators.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

public class HeatGeneratorBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
    public static final int INPUT_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int CHARGE_SLOT = 2;
    public static final int CONTAINER_SIZE = 3;

    public static final int ENERGY_CAPACITY = 20_000;
    public static final int MAX_OUTPUT = 1_000;
    public static final int LAVA_CAPACITY = 4_000;

    public static final int TEMP_PER_LAVA_SIDE = 100;
    public static final int FE_PER_LAVA_SIDE = 15;
    public static final int FE_FROM_INTERNAL_LAVA = 100;
    public static final int LAVA_BURN_MB_PER_TICK = 1;

    private static final int[] ALL_SLOTS = new int[]{INPUT_SLOT, OUTPUT_SLOT, CHARGE_SLOT};
    private static final int[] NO_SLOTS = new int[0];

    private int temperature = 0;
    private int currentGeneration = 0;
    private int scanCooldown = 0;

    private final SimpleContainer inventory = new SimpleContainer(CONTAINER_SIZE) {
        @Override
        public void setChanged() {
            super.setChanged();
            HeatGeneratorBlockEntity.this.setChanged();
        }
    };

    private final FluidStacksResourceHandler lavaStorage = new FluidStacksResourceHandler(1, LAVA_CAPACITY) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.isEmpty() || resource.getFluid() == Fluids.LAVA;
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            super.onContentsChanged(index, previousContents);
            HeatGeneratorBlockEntity.this.setChanged();
            HeatGeneratorBlockEntity.this.syncToClient();
        }
    };

    private final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(ENERGY_CAPACITY, 0, MAX_OUTPUT) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            HeatGeneratorBlockEntity.this.setChanged();
        }
    };

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int energy = energyStorage.getAmountAsInt();
            return switch (index) {
                case 0 -> energy & 0xFFFF;
                case 1 -> (energy >> 16) & 0xFFFF;
                case 2 -> ENERGY_CAPACITY & 0xFFFF;
                case 3 -> (ENERGY_CAPACITY >> 16) & 0xFFFF;
                case 4 -> temperature;
                case 5 -> currentGeneration;
                case 6 -> lavaStorage.getAmountAsInt(0);
                case 7 -> LAVA_CAPACITY;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 8;
        }
    };

    public HeatGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEAT_GENERATOR.get(), pos, state);
    }

    private void syncToClient() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public Container getInventory() {
        return this.inventory;
    }

    public ResourceHandler<FluidResource> getLavaStorage() {
        return this.lavaStorage;
    }

    public EnergyHandler getEnergyStorage() {
        return this.energyStorage;
    }

    public int getTemperature() {
        return this.temperature;
    }

    public int getCurrentGeneration() {
        return this.currentGeneration;
    }

    public ContainerData getData() {
        return this.data;
    }

    @Nullable
    public EnergyHandler getEnergyHandlerForSide(@Nullable Direction side) {
        if (side == null || side == Direction.DOWN) {
            return this.energyStorage;
        }
        Direction facing = this.getBlockState().getValue(HeatGeneratorBlock.FACING);
        if (side == facing || side == facing.getOpposite()) {
            return this.energyStorage;
        }
        return null;
    }

    @Nullable
    public ResourceHandler<FluidResource> getFluidHandlerForSide(@Nullable Direction side) {
        if (side == null || side == Direction.UP || side == Direction.DOWN) {
            return this.lavaStorage;
        }
        Direction facing = this.getBlockState().getValue(HeatGeneratorBlock.FACING);
        if (side == facing || side == facing.getOpposite()) {
            return this.lavaStorage;
        }
        return null;
    }

    private final ResourceHandler<ItemResource> itemCapHandler = new ResourceHandler<>() {
        private final ResourceHandler<ItemResource> delegate = VanillaContainerWrapper.of(HeatGeneratorBlockEntity.this.inventory);

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public ItemResource getResource(int index) {
            return delegate.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return delegate.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            return delegate.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            if (!delegate.isValid(index, resource)) return false;
            ItemStack stack = resource.toStack();
            if (index == INPUT_SLOT) return hasLava(stack);
            if (index == CHARGE_SLOT) return canChargeItem(stack);
            return false;
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (index != INPUT_SLOT && index != CHARGE_SLOT) return 0;
            return delegate.insert(index, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            if (index != OUTPUT_SLOT) return 0;
            return delegate.extract(index, resource, amount, transaction);
        }
    };

    @Nullable
    public ResourceHandler<ItemResource> getItemCapHandler(@Nullable Direction side) {
        if (side == null || side == Direction.UP || side == Direction.DOWN) {
            return this.itemCapHandler;
        }
        Direction facing = this.getBlockState().getValue(HeatGeneratorBlock.FACING);
        if (side == facing || side == facing.getOpposite()) {
            return this.itemCapHandler;
        }
        return null;
    }

    //#region Tick
    public void tickServer() {
        if (this.level == null || this.level.isClientSide()) return;

        processLavaInputSlot();

        if (this.scanCooldown <= 0) {
            updateHeatFromSurroundings();
            this.scanCooldown = 20;
        } else {
            this.scanCooldown--;
        }

        int passiveGen = (this.temperature / TEMP_PER_LAVA_SIDE) * FE_PER_LAVA_SIDE;
        int internalGen = 0;

        int currentEnergy = this.energyStorage.getAmountAsInt();
        int storedLava = this.lavaStorage.getAmountAsInt(0);

        if (currentEnergy < ENERGY_CAPACITY && storedLava >= LAVA_BURN_MB_PER_TICK) {
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = this.lavaStorage.extract(0, FluidResource.of(Fluids.LAVA), LAVA_BURN_MB_PER_TICK, tx);
                if (extracted == LAVA_BURN_MB_PER_TICK) {
                    tx.commit();
                    internalGen = FE_FROM_INTERNAL_LAVA;
                }
            }
        }

        int totalGen = passiveGen + internalGen;
        if (this.currentGeneration != totalGen) {
            this.currentGeneration = totalGen;
        }

        if (totalGen > 0 && currentEnergy < ENERGY_CAPACITY) {
            this.energyStorage.set(Math.min(ENERGY_CAPACITY, currentEnergy + totalGen));
        }

        chargeItemInSlot();
    }

    private void processLavaInputSlot() {
        ItemStack inputStack = this.inventory.getItem(INPUT_SLOT);
        if (inputStack.isEmpty()) return;

        SimpleContainer tempSlot = new SimpleContainer(inputStack.copyWithCount(1));
        ItemAccess slotAccess = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(tempSlot), 0);
        ResourceHandler<FluidResource> itemFluidHandler = slotAccess.getCapability(Capabilities.Fluid.ITEM);

        if (itemFluidHandler == null) return;

        if (drainLavaFromItem(itemFluidHandler, this.lavaStorage)) {
            ItemStack resultStack = tempSlot.getItem(0);

            boolean stillHasLava = false;
            for (int i = 0; i < itemFluidHandler.size(); i++) {
                FluidResource res = itemFluidHandler.getResource(i);
                if (!res.isEmpty() && res.is(FluidTags.LAVA) && itemFluidHandler.getAmountAsLong(i) > 0) {
                    stillHasLava = true;
                    break;
                }
            }

            if (stillHasLava) {
                if (inputStack.getCount() == 1) {
                    this.inventory.setItem(INPUT_SLOT, resultStack);
                    this.setChanged();
                } else if (canMoveResultToOutput(resultStack)) {
                    inputStack.shrink(1);
                    placeInOutput(resultStack);
                    this.setChanged();
                }
            } else {
                if (canMoveResultToOutput(resultStack)) {
                    inputStack.shrink(1);
                    placeInOutput(resultStack);
                    this.setChanged();
                }
            }
        }
    }

    private static boolean drainLavaFromItem(ResourceHandler<FluidResource> source, ResourceHandler<FluidResource> target) {
        for (int i = 0; i < source.size(); i++) {
            FluidResource resource = source.getResource(i);
            if (resource.isEmpty() || !resource.is(FluidTags.LAVA)) continue;

            FluidResource targetLava = FluidResource.of(Fluids.LAVA);
            int maxAmount;
            try (Transaction sim = Transaction.openRoot()) {
                int canExtract = source.extract(i, resource, LAVA_CAPACITY, sim);
                maxAmount = target.insert(targetLava, canExtract, sim);
            }
            if (maxAmount > 0) {
                try (Transaction tx = Transaction.openRoot()) {
                    if (source.extract(i, resource, maxAmount, tx) == maxAmount
                            && target.insert(targetLava, maxAmount, tx) == maxAmount) {
                        tx.commit();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean canMoveResultToOutput(ItemStack resultStack) {
        if (resultStack.isEmpty()) return true;
        ItemStack outputStack = this.inventory.getItem(OUTPUT_SLOT);
        if (outputStack.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(outputStack, resultStack)
                && outputStack.getCount() + resultStack.getCount() <= outputStack.getMaxStackSize();
    }

    private void placeInOutput(ItemStack resultStack) {
        if (resultStack.isEmpty()) return;
        ItemStack outputStack = this.inventory.getItem(OUTPUT_SLOT);
        if (outputStack.isEmpty()) {
            this.inventory.setItem(OUTPUT_SLOT, resultStack);
        } else {
            outputStack.grow(resultStack.getCount());
        }
    }

    public void updateHeatFromSurroundings() {
        if (this.level == null) return;

        int lavaSides = 0;
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = this.worldPosition.relative(dir);
            FluidState fluidState = this.level.getFluidState(neighborPos);

            if (fluidState.is(FluidTags.LAVA)) {
                lavaSides++;
            }
        }

        int newTemp = lavaSides * TEMP_PER_LAVA_SIDE;
        if (this.temperature != newTemp) {
            this.temperature = newTemp;
            this.setChanged();
        }
    }

    private void chargeItemInSlot() {
        ItemStack stack = this.inventory.getItem(CHARGE_SLOT);
        if (stack.isEmpty() || this.energyStorage.getAmountAsInt() <= 0) return;

        ItemAccess slotAccess = ItemAccess.forHandlerIndex(
                VanillaContainerWrapper.of(this.inventory), CHARGE_SLOT
        );
        EnergyHandler itemEnergy = slotAccess.getCapability(Capabilities.Energy.ITEM);
        if (itemEnergy == null) return;

        int available = Math.min(this.energyStorage.getAmountAsInt(), MAX_OUTPUT);
        if (available <= 0) return;

        int accepted;
        try (Transaction sim = Transaction.openRoot()) {
            accepted = itemEnergy.insert(available, sim);
        }

        if (accepted > 0) {
            try (Transaction tx = Transaction.openRoot()) {
                int inserted = itemEnergy.insert(accepted, tx);
                if (inserted > 0) {
                    tx.commit();
                    this.energyStorage.set(this.energyStorage.getAmountAsInt() - inserted);
                    this.setChanged();
                }
            }
        }
    }

    public static boolean canChargeItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        EnergyHandler handler = access.getCapability(Capabilities.Energy.ITEM);
        if (handler == null) return false;

        return handler.getCapacityAsInt() > 0;
    }
    //#endregion

    //#region WorldlyContainer
    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP || side == Direction.DOWN) return ALL_SLOTS;
        Direction facing = this.getBlockState().getValue(HeatGeneratorBlock.FACING);
        if (side == facing || side == facing.getOpposite()) return ALL_SLOTS;
        return NO_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        if (index == INPUT_SLOT) return hasLava(stack);
        if (index == CHARGE_SLOT) return canChargeItem(stack);
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return index == OUTPUT_SLOT;
    }

    @Override
    public int getContainerSize() {
        return this.inventory.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.inventory.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return this.inventory.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return this.inventory.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.setItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inventory.clearContent();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);

        int energy = this.energyStorage.getAmountAsInt();
        if (energy > 0) {
            components.set(ModDataComponents.STORED_ENERGY.get(), energy);
        }

        FluidResource resource = this.lavaStorage.getResource(0);
        int amount = this.lavaStorage.getAmountAsInt(0);
        if (!resource.isEmpty() && amount > 0) {
            FluidStack stack = new FluidStack(resource.getFluid(), amount);
            components.set(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.copyOf(stack));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);

        Integer storedEnergy = componentInput.get(ModDataComponents.STORED_ENERGY.get());
        if (storedEnergy != null && storedEnergy > 0) {
            this.energyStorage.set(Math.min(storedEnergy, ENERGY_CAPACITY));
        }

        SimpleFluidContent content = componentInput.get(ModDataComponents.STORED_FLUID.get());
        if (content != null && !content.isEmpty()) {
            FluidStack stack = content.copy();
            if (stack.getFluid() == Fluids.LAVA) {
                this.lavaStorage.set(0, FluidResource.of(stack.getFluid()), Math.min(stack.getAmount(), LAVA_CAPACITY));
            }
        }
    }
    //#endregion

    //#region Menu, Save, Load and Client Sync
    @Override
    public Component getDisplayName() {
        return Component.translatable("container.xgenerators.heat_generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new HeatGeneratorMenu(containerId, playerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.inventory.getItems());

        output.putInt("Energy", this.energyStorage.getAmountAsInt());
        output.putInt("Temperature", this.temperature);

        FluidResource resource = this.lavaStorage.getResource(0);
        int amount = this.lavaStorage.getAmountAsInt(0);
        if (!resource.isEmpty() && amount > 0) {
            Identifier fluidId = BuiltInRegistries.FLUID.getKey(resource.getFluid());
            output.putString("FluidId", fluidId.toString());
            output.putInt("FluidAmount", amount);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.inventory.getItems());

        int energy = input.getIntOr("Energy", 0);
        this.energyStorage.set(Math.max(0, Math.min(energy, ENERGY_CAPACITY)));
        this.temperature = input.getIntOr("Temperature", 0);

        String fluidIdStr = input.getStringOr("FluidId", "");
        int amount = input.getIntOr("FluidAmount", 0);
        if (!fluidIdStr.isEmpty() && amount > 0) {
            Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(fluidIdStr));
            if (fluid == Fluids.LAVA) {
                this.lavaStorage.set(0, FluidResource.of(fluid), Math.min(amount, LAVA_CAPACITY));
            }
        } else {
            this.lavaStorage.set(0, FluidResource.EMPTY, 0);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            Containers.dropContents(this.level, pos, this.inventory);
        }
        super.preRemoveSideEffects(pos, state);
    }
    //#endregion

    public static boolean hasLava(ItemStack stack) {
        if (stack.isEmpty()) return false;
        SimpleContainer temp = new SimpleContainer(stack.copyWithCount(1));
        ItemAccess access = ItemAccess.forHandlerIndex(VanillaContainerWrapper.of(temp), 0);
        ResourceHandler<FluidResource> handler = access.getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) return false;

        for (int i = 0; i < handler.size(); i++) {
            FluidResource res = handler.getResource(i);
            if (!res.isEmpty() && res.is(FluidTags.LAVA) && handler.getAmountAsLong(i) > 0) {
                return true;
            }
        }
        return false;
    }
}
