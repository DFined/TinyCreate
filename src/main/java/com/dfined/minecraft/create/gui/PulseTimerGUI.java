package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.gui.ModWidget;
import com.dfined.minecraft.create.components.TinyPulseTimer;
import com.dfined.minecraft.create.network.PulseTimerSync;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class PulseTimerGUI extends Screen {

    private static final int WIDTH = 190;
    private static final int HEIGHT = 160;

    private final PanelTile panelTile;
    private final Integer cellIndex;
    private final TinyPulseTimer timerCell;
    private ModWidget durationCount;
    private ModWidget intervalCount;
    private Button invertButton;

    private final ResourceLocation GUI = ResourceLocation.fromNamespaceAndPath(TinyRedstone.MODID, "textures/gui/transparent.png");

    public PulseTimerGUI(PanelTile panelTile, Integer cellIndex, TinyPulseTimer timerCell) {
        super(Component.literal("Pulse Timer"));
        this.panelTile = panelTile;
        this.cellIndex = cellIndex;
        this.timerCell = timerCell;
    }

    @Override
    protected void init() {
        int relX = (this.width - WIDTH) / 2;
        int relY = (this.height - HEIGHT) / 2;
        
        Integer durationTicks = timerCell.getDurationTicks();
        float dSeconds = durationTicks.floatValue() / 20f;
        this.durationCount = new ModWidget(relX, relY + 38, WIDTH, 20, Component.literal(durationTicks + " ticks (" + dSeconds + " seconds)"))
                .setTextHAlignment(ModWidget.HAlignment.CENTER).setTextVAlignment(ModWidget.VAlignment.MIDDLE);

        Integer intervalTicks = timerCell.getIntervalTicks();
        float iSeconds = intervalTicks.floatValue() / 20f;
        this.intervalCount = new ModWidget(relX, relY + 93, WIDTH, 20, Component.literal(intervalTicks + " ticks (" + iSeconds + " seconds)"))
                .setTextHAlignment(ModWidget.HAlignment.CENTER).setTextVAlignment(ModWidget.VAlignment.MIDDLE);

        addRenderableWidget(new ModWidget(relX - 1, relY - 1, WIDTH + 2, HEIGHT + 2, 0xAA000000));
        addRenderableWidget(new ModWidget(relX, relY, WIDTH, HEIGHT, 0x88EEEEEE));

        invertButton = ModWidget.buildButton(relX + 15, relY + 118, 60, 20, Component.literal(timerCell.isInvert() ? "Inverted" : "Normal"), button -> toggleInvert());
        addRenderableWidget(invertButton);

        addRenderableWidget(ModWidget.buildButton(relX + 85, relY + 118, 80, 20, Component.translatable("tinyredstone.close"), button -> close()));
        
        addRenderableWidget(this.durationCount);
        addRenderableWidget(this.intervalCount);

        addRenderableWidget(new ModWidget(relX, relY + 3, WIDTH - 2, 20, Component.literal("Set Pulse Duration")))
                .setTextHAlignment(ModWidget.HAlignment.CENTER);
        addRenderableWidget(ModWidget.buildButton(relX + 15, relY + 15, 20, 20, Component.nullToEmpty("---"), button -> changeDuration(-200)));
        addRenderableWidget(ModWidget.buildButton(relX + 40, relY + 15, 20, 20, Component.nullToEmpty("--"), button -> changeDuration(-20)));
        addRenderableWidget(ModWidget.buildButton(relX + 65, relY + 15, 20, 20, Component.nullToEmpty("-"), button -> changeDuration(-1)));
        addRenderableWidget(ModWidget.buildButton(relX + 105, relY + 15, 20, 20, Component.nullToEmpty("+"), button -> changeDuration(1)));
        addRenderableWidget(ModWidget.buildButton(relX + 130, relY + 15, 20, 20, Component.nullToEmpty("++"), button -> changeDuration(20)));
        addRenderableWidget(ModWidget.buildButton(relX + 155, relY + 15, 20, 20, Component.nullToEmpty("+++"), button -> changeDuration(200)));

        addRenderableWidget(new ModWidget(relX, relY + 58, WIDTH - 2, 20, Component.literal("Set Pulse Interval")))
                .setTextHAlignment(ModWidget.HAlignment.CENTER);
        addRenderableWidget(ModWidget.buildButton(relX + 15, relY + 70, 20, 20, Component.nullToEmpty("---"), button -> changeInterval(-200)));
        addRenderableWidget(ModWidget.buildButton(relX + 40, relY + 70, 20, 20, Component.nullToEmpty("--"), button -> changeInterval(-20)));
        addRenderableWidget(ModWidget.buildButton(relX + 65, relY + 70, 20, 20, Component.nullToEmpty("-"), button -> changeInterval(-1)));
        addRenderableWidget(ModWidget.buildButton(relX + 105, relY + 70, 20, 20, Component.nullToEmpty("+"), button -> changeInterval(1)));
        addRenderableWidget(ModWidget.buildButton(relX + 130, relY + 70, 20, 20, Component.nullToEmpty("++"), button -> changeInterval(20)));
        addRenderableWidget(ModWidget.buildButton(relX + 155, relY + 70, 20, 20, Component.nullToEmpty("+++"), button -> changeInterval(200)));
    }

    private void close() {
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }

    private void toggleInvert() {
        timerCell.setInvert(!timerCell.isInvert());
        invertButton.setMessage(Component.literal(timerCell.isInvert() ? "Inverted" : "Normal"));
        sendUpdate();
    }

    private void changeDuration(int change) {
        timerCell.setDurationTicks(timerCell.getDurationTicks() + change);
        if (timerCell.getDurationTicks() > timerCell.getIntervalTicks()) {
            timerCell.setIntervalTicks(timerCell.getDurationTicks());
        }
        updateLabels();
        sendUpdate();
    }
    
    private void changeInterval(int change) {
        timerCell.setIntervalTicks(timerCell.getIntervalTicks() + change);
        if (timerCell.getIntervalTicks() < timerCell.getDurationTicks()) {
            timerCell.setDurationTicks(timerCell.getIntervalTicks());
        }
        updateLabels();
        sendUpdate();
    }

    private void updateLabels() {
        int relX = (this.width - WIDTH) / 2;
        int relY = (this.height - HEIGHT) / 2;

        this.removeWidget(this.durationCount);
        this.removeWidget(this.intervalCount);

        Integer durationTicks = timerCell.getDurationTicks();
        float dSeconds = durationTicks.floatValue() / 20f;
        this.durationCount = new ModWidget(relX, relY + 38, WIDTH, 20, Component.literal(durationTicks + " ticks (" + dSeconds + " seconds)"))
                .setTextHAlignment(ModWidget.HAlignment.CENTER).setTextVAlignment(ModWidget.VAlignment.MIDDLE);

        Integer intervalTicks = timerCell.getIntervalTicks();
        float iSeconds = intervalTicks.floatValue() / 20f;
        this.intervalCount = new ModWidget(relX, relY + 93, WIDTH, 20, Component.literal(intervalTicks + " ticks (" + iSeconds + " seconds)"))
                .setTextHAlignment(ModWidget.HAlignment.CENTER).setTextVAlignment(ModWidget.VAlignment.MIDDLE);

        addRenderableWidget(this.durationCount);
        addRenderableWidget(this.intervalCount);
    }

    private void sendUpdate() {
        TinyCreateNetworkHandler.sendToServer(new PulseTimerSync(panelTile.getBlockPos(), cellIndex, timerCell.getDurationTicks(), timerCell.getIntervalTicks(), timerCell.isInvert()));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        RenderSystem.setShaderTexture(0, GUI);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        if (minecraft == null){
            return;
        }
        this.minecraft.getTextureManager().bindForSetup(GUI);
        int relX = (this.width - WIDTH) / 2;
        int relY = (this.height - HEIGHT) / 2;
        guiGraphics.blit(GUI, relX, relY, 0, 0, WIDTH, HEIGHT);

        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    public static void open(PanelTile panelTile, Integer cellIndex, TinyPulseTimer timerCell) {
        Minecraft.getInstance().setScreen(new PulseTimerGUI(panelTile, cellIndex, timerCell));
    }
}
