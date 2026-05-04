package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.gui.ModWidget;
import com.dfined.minecraft.create.components.TinyPulseExtender;
import com.dfined.minecraft.create.network.PulseLengthenerTickSync;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class PulseLengthenerGUI extends Screen {

    private static final int WIDTH = 190;
    private static final int HEIGHT = 140;

    private final PanelTile panelTile;
    private final Integer cellIndex;
    private final TinyPulseExtender lengthenerCell;
    private ModWidget tickCount;
    private Button invertButton;

    private final ResourceLocation GUI = ResourceLocation.fromNamespaceAndPath(TinyRedstone.MODID, "textures/gui/transparent.png");

    public PulseLengthenerGUI(PanelTile panelTile, Integer cellIndex, TinyPulseExtender lengthenerCell) {
        super(Component.literal("Pulse Lengthener"));
        this.panelTile = panelTile;
        this.cellIndex = cellIndex;
        this.lengthenerCell = lengthenerCell;
    }

    @Override
    protected void init() {
        int relX = (this.width - WIDTH) / 2;
        int relY = (this.height - HEIGHT) / 2;
        Integer maxTicks = lengthenerCell.getMaxTicks();

        float tSeconds = maxTicks.floatValue() / 20f;
        this.tickCount = new ModWidget(relX, relY + 38, WIDTH, 20, Component.literal(maxTicks + " ticks (" + tSeconds + " seconds)"))
                .setTextHAlignment(ModWidget.HAlignment.CENTER).setTextVAlignment(ModWidget.VAlignment.MIDDLE);

        addRenderableWidget(new ModWidget(relX - 1, relY - 1, WIDTH + 2, HEIGHT + 2, 0xAA000000));
        addRenderableWidget(new ModWidget(relX, relY, WIDTH, HEIGHT, 0x88EEEEEE));

        invertButton = ModWidget.buildButton(relX + 15, relY + 48, 60, 20, Component.literal(lengthenerCell.isInvert() ? "Inverted" : "Normal"), button -> toggleInvert());
        addRenderableWidget(invertButton);

        addRenderableWidget(ModWidget.buildButton(relX + 85, relY + 48, 80, 20, Component.translatable("tinyredstone.close"), button -> close()));
        addRenderableWidget(this.tickCount);

        addRenderableWidget(new ModWidget(relX, relY + 3, WIDTH - 2, 20, Component.literal("Set tick delay")))
                .setTextHAlignment(ModWidget.HAlignment.CENTER);
        addRenderableWidget(ModWidget.buildButton(relX + 15, relY + 15, 20, 20, Component.nullToEmpty("---"), button -> changeTicks(-200)));
        addRenderableWidget(ModWidget.buildButton(relX + 40, relY + 15, 20, 20, Component.nullToEmpty("--"), button -> changeTicks(-20)));
        addRenderableWidget(ModWidget.buildButton(relX + 65, relY + 15, 20, 20, Component.nullToEmpty("-"), button -> changeTicks(-1)));

        addRenderableWidget(ModWidget.buildButton(relX + 105, relY + 15, 20, 20, Component.nullToEmpty("+"), button -> changeTicks(1)));
        addRenderableWidget(ModWidget.buildButton(relX + 130, relY + 15, 20, 20, Component.nullToEmpty("++"), button -> changeTicks(20)));
        addRenderableWidget(ModWidget.buildButton(relX + 155, relY + 15, 20, 20, Component.nullToEmpty("+++"), button -> changeTicks(200)));

        addRenderableWidget(new ModWidget(relX, relY + 73, WIDTH - 2, 20, Component.translatable("tinyredstone.gui.repeater.msg2"), 0xFFFFFFFF))
                .setTextHAlignment(ModWidget.HAlignment.CENTER);
        addRenderableWidget(new ModWidget(relX, relY + 88, WIDTH - 2, 20, Component.translatable("tinyredstone.gui.repeater.msg3"), 0xFFFFFFFF))
                .setTextHAlignment(ModWidget.HAlignment.CENTER);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scroll) {
        if (
                mouseX > (double) (this.width - WIDTH) / 2 &&
                        mouseX < (double) (this.width + WIDTH) / 2 &&
                        mouseY > (double) (this.height - HEIGHT) / 2 &&
                        mouseY < (double) (this.height + HEIGHT) / 2
        ) {
            if (scroll != 0) {
                double dScroll = scroll;
                if (hasShiftDown())
                    dScroll *= 20;
                changeTicks((int) dScroll);
                return true;
            }
            return false;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scroll);
    }

    private void close() {
        minecraft.setScreen(null);
    }

    private void toggleInvert() {
        lengthenerCell.setInvert(!lengthenerCell.isInvert());
        invertButton.setMessage(Component.literal(lengthenerCell.isInvert() ? "Inverted" : "Normal"));
        TinyCreateNetworkHandler.sendToServer(new PulseLengthenerTickSync(panelTile.getBlockPos(), cellIndex, lengthenerCell.getMaxTicks(), lengthenerCell.isInvert()));
    }

    private void changeTicks(int change) {
        lengthenerCell.setMaxTicks(lengthenerCell.getMaxTicks() + change);

        TinyCreateNetworkHandler.sendToServer(new PulseLengthenerTickSync(panelTile.getBlockPos(), cellIndex, lengthenerCell.getMaxTicks(), lengthenerCell.isInvert()));

        int relX = (this.width - WIDTH) / 2;
        int relY = (this.height - HEIGHT) / 2;

        Integer maxTicks = lengthenerCell.getMaxTicks();
        this.removeWidget(this.tickCount);
        float tSeconds = maxTicks.floatValue() / 20f;
        this.tickCount = new ModWidget(relX, relY + 38, WIDTH, 20, Component.literal(maxTicks + " ticks (" + tSeconds + " seconds)"))
                .setTextHAlignment(ModWidget.HAlignment.CENTER).setTextVAlignment(ModWidget.VAlignment.MIDDLE);
        addRenderableWidget(this.tickCount);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        RenderSystem.setShaderTexture(0, GUI);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        this.minecraft.getTextureManager().bindForSetup(GUI);
        int relX = (this.width - WIDTH) / 2;
        int relY = (this.height - HEIGHT) / 2;
        guiGraphics.blit(GUI, relX, relY, 0, 0, WIDTH, HEIGHT);

        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    public static void open(PanelTile panelTile, Integer cellIndex, TinyPulseExtender lengthenerCell) {
        Minecraft.getInstance().setScreen(new PulseLengthenerGUI(panelTile, cellIndex, lengthenerCell));
    }
}
