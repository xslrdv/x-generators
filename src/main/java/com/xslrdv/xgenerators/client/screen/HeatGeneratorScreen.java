package com.xslrdv.xgenerators.client.screen;

import com.xslrdv.xgenerators.XGenerators;
import com.xslrdv.xgenerators.menu.HeatGeneratorMenu;
import com.xslrdv.xgenerators.util.AmountFormatter;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import java.util.List;
import java.util.Optional;

public class HeatGeneratorScreen extends AbstractContainerScreen<HeatGeneratorMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(XGenerators.MODID, "textures/gui/heat_generator.png");

    private static final int TEMP_GAUGE_X = 8;
    private static final int TEMP_GAUGE_Y = 21;
    private static final int TEMP_GAUGE_WIDTH = 4;
    private static final int TEMP_GAUGE_HEIGHT = 43;
    private static final int TEMP_TEX_U = 197;
    private static final int TEMP_TEX_V = 1;

    private static final int LAVA_GAUGE_X = 81;
    private static final int LAVA_GAUGE_Y = 21;
    private static final int LAVA_GAUGE_WIDTH = 14;
    private static final int LAVA_GAUGE_HEIGHT = 43;
    private static final int LAVA_TEX_U = 177;
    private static final int LAVA_TEX_V = 1;

    private static final int ENERGY_GAUGE_X = 164;
    private static final int ENERGY_GAUGE_Y = 21;
    private static final int ENERGY_GAUGE_WIDTH = 4;
    private static final int ENERGY_GAUGE_HEIGHT = 43;
    private static final int ENERGY_TEX_U = 192;
    private static final int ENERGY_TEX_V = 1;

    public HeatGeneratorScreen(HeatGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 166);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        extractVerticalGauge(
                guiGraphics,
                x + TEMP_GAUGE_X, y + TEMP_GAUGE_Y,
                TEMP_TEX_U, TEMP_TEX_V,
                TEMP_GAUGE_WIDTH, TEMP_GAUGE_HEIGHT,
                this.menu.getTemperature(), this.menu.getMaxTemperature()
        );

        extractVerticalGauge(
                guiGraphics,
                x + LAVA_GAUGE_X, y + LAVA_GAUGE_Y,
                LAVA_TEX_U, LAVA_TEX_V,
                LAVA_GAUGE_WIDTH, LAVA_GAUGE_HEIGHT,
                this.menu.getLavaAmount(), this.menu.getLavaCapacity()
        );

        extractVerticalGauge(
                guiGraphics,
                x + ENERGY_GAUGE_X, y + ENERGY_GAUGE_Y,
                ENERGY_TEX_U, ENERGY_TEX_V,
                ENERGY_GAUGE_WIDTH, ENERGY_GAUGE_HEIGHT,
                this.menu.getEnergyAmount(), this.menu.getEnergyCapacity()
        );

        extractTemperatureText(guiGraphics, x, y);
    }

    private void extractVerticalGauge(GuiGraphicsExtractor guiGraphics, int x, int y,
                                      int texU, int texV, int width, int height,
                                      int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) {
            return;
        }

        int filledHeight = (int) Math.ceil((double) amount / capacity * height);
        filledHeight = Math.min(filledHeight, height);
        if (filledHeight <= 0) {
            return;
        }

        int yOffset = height - filledHeight;

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                x, y + yOffset,
                texU, texV + yOffset,
                width, filledHeight,
                256, 256
        );
    }

    private void extractTemperatureText(GuiGraphicsExtractor guiGraphics, int guiLeft, int guiTop) {
        int temp = this.menu.getTemperature();
        int gen = this.menu.getCurrentGeneration();

        int textX = guiLeft + TEMP_GAUGE_X + TEMP_GAUGE_WIDTH + 3;
        int topTextY = guiTop + TEMP_GAUGE_Y + 2;
        int bottomOffsetY = Math.round((TEMP_GAUGE_HEIGHT - 10) / 0.75f);

        float scale = 0.75f;
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(textX, topTextY);
        guiGraphics.pose().scale(scale, scale);

        guiGraphics.text(this.font, temp + " °C", 0, 0, 0xFFFFAA00, true);
        guiGraphics.text(this.font, AmountFormatter.format(gen) + " FE/t", 0, bottomOffsetY, 0xFFAAAAAA, true);

        guiGraphics.pose().popMatrix();
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractTooltip(guiGraphics, mouseX, mouseY);

        if (this.isHovering(TEMP_GAUGE_X, TEMP_GAUGE_Y, TEMP_GAUGE_WIDTH, TEMP_GAUGE_HEIGHT, mouseX, mouseY)) {
            int temp = this.menu.getTemperature();
            int maxTemp = this.menu.getMaxTemperature();
            int gen = this.menu.getCurrentGeneration();

            List<Component> tooltip = List.of(
                    Component.translatable("gui.xgenerators.heat_generator.temperature"),
                    Component.literal(temp + " / " + maxTemp + " °C").withStyle(ChatFormatting.GOLD),
                    Component.literal(AmountFormatter.format(gen) + " FE/t").withStyle(ChatFormatting.GRAY)
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }

        if (this.isHovering(LAVA_GAUGE_X, LAVA_GAUGE_Y, LAVA_GAUGE_WIDTH, LAVA_GAUGE_HEIGHT, mouseX, mouseY)) {
            int amount = this.menu.getLavaAmount();
            int capacity = this.menu.getLavaCapacity();

            Component name = amount <= 0
                    ? Component.translatable("gui.xgenerators.heat_generator.empty")
                    : FluidResource.of(Fluids.LAVA).getHoverName();

            List<Component> tooltip = List.of(
                    name,
                    Component.literal(AmountFormatter.formatFluid(amount, capacity)).withStyle(ChatFormatting.GRAY)
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }

        if (this.isHovering(ENERGY_GAUGE_X, ENERGY_GAUGE_Y, ENERGY_GAUGE_WIDTH, ENERGY_GAUGE_HEIGHT, mouseX, mouseY)) {
            int amount = this.menu.getEnergyAmount();
            int capacity = this.menu.getEnergyCapacity();

            List<Component> tooltip = List.of(
                    Component.translatable("gui.xgenerators.heat_generator.energy"),
                    Component.literal(AmountFormatter.formatEnergy(amount, capacity)).withStyle(ChatFormatting.GRAY)
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }
}
