package com.xslrdv.xgenerators.menu;

import com.xslrdv.xgenerators.block.entity.HeatGeneratorBlockEntity;
import com.xslrdv.xgenerators.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class HeatGeneratorMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    // Client
    public HeatGeneratorMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, new SimpleContainer(3), new SimpleContainerData(8));
    }

    // Server
    public HeatGeneratorMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.HEAT_GENERATOR.get(), containerId);
        checkContainerSize(container, 3);
        checkContainerDataCount(data, 8);
        this.container = container;
        this.data = data;

        this.addSlot(new Slot(container, 0, 52, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return HeatGeneratorBlockEntity.hasLava(stack);
            }
        });

        this.addSlot(new Slot(container, 1, 112, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        this.addSlot(new Slot(container, 2, 142, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return HeatGeneratorBlockEntity.canChargeItem(stack);
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        this.addDataSlots(data);
    }

    public int getEnergyAmount() {
        return (this.data.get(0) & 0xFFFF) | (this.data.get(1) << 16);
    }

    public int getEnergyCapacity() {
        return (this.data.get(2) & 0xFFFF) | (this.data.get(3) << 16);
    }

    public int getTemperature() {
        return this.data.get(4);
    }

    public int getCurrentGeneration() {
        return this.data.get(5);
    }

    public int getLavaAmount() {
        return this.data.get(6);
    }

    public int getLavaCapacity() {
        return this.data.get(7);
    }

    public int getMaxTemperature() {
        return HeatGeneratorBlockEntity.TEMP_PER_LAVA_SIDE * 6;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (index < 3) {
            if (!moveItemStackTo(sourceStack, 3, 39, true)) return ItemStack.EMPTY;
        } else if (HeatGeneratorBlockEntity.hasLava(sourceStack)) {
            if (!moveItemStackTo(sourceStack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (HeatGeneratorBlockEntity.canChargeItem(sourceStack)) {
            if (!moveItemStackTo(sourceStack, 2, 3, false)) return ItemStack.EMPTY;
        } else if (index < 30) {
            if (!moveItemStackTo(sourceStack, 30, 39, false)) return ItemStack.EMPTY;
        } else if (index < 39) {
            if (!moveItemStackTo(sourceStack, 3, 30, false)) return ItemStack.EMPTY;
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
