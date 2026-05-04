package com.dfined.minecraft.create.gui;

import com.dfined.minecraft.create.network.LinkSyncPacket;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

public class RedstoneLinkGUI extends AbstractContainerScreen<LinkMenu> {

    private final ResourceLocation GUI = ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "textures/gui/tiny_redstone_link.png");

    public RedstoneLinkGUI(LinkMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();

        Button modeButton = Button.builder(Component.literal(this.menu.isTransmitter() ? "Mode: Transmitter" : "Mode: Receiver"), button -> {
            this.menu.setTransmitter(!this.menu.isTransmitter());
            button.setMessage(Component.literal(this.menu.isTransmitter() ? "Mode: Transmitter" : "Mode: Receiver"));
            TinyCreateNetworkHandler.sendToServer(new LinkSyncPacket(this.menu.getPos(), this.menu.getCellIndex(), this.menu.isTransmitter(), this.menu.getFreq1(), this.menu.getFreq2()));
        }).bounds(this.leftPos + 38, this.topPos + 15, 100, 12).build();
        
        addRenderableWidget(modeButton);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderTexture(0, GUI);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        guiGraphics.blit(GUI, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 176, 166);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }
}
