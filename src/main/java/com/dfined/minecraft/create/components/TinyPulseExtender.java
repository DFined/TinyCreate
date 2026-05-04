package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.gui.PulseLengthenerGUI;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class TinyPulseExtender implements IPanelCell {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/repeater");
    public static final ResourceLocation CUBE_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/purple_terracotta");
    public static final TextureAtlasSprite TEXTURE_ATLAS_SPRITE = RenderHelper.getSprite(TEXTURE);
    public static final TextureAtlasSprite CUBE_ATLAS_SPRITE = RenderHelper.getSprite(CUBE_TEXTURE);
    private int currentPower = 0;
    private int tickCounter = 0;
    private int maxTicks = 20;
    private boolean active = false;
    private boolean invert = false;
    private boolean dirty = false;
    private int targetPower = 0;

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        VertexConsumer builder = buffer.getBuffer((double) alpha == (double) 1.0F ? RenderType.solid() : RenderType.translucent());

        matrixStack.pushPose();
        matrixStack.translate(0, 0, 0.125);
        matrixStack.scale(1f, 1f, 0.125f);
        RenderHelper.drawCube(matrixStack, builder, TEXTURE_ATLAS_SPRITE, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();

        int color = 0xFFFFFFFF;
        matrixStack.pushPose();
        matrixStack.translate(0.25, 0.25, 0.125f + 0.001f);
        matrixStack.scale(0.5f, 0.5f, 1);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, 1,
                CUBE_ATLAS_SPRITE.getU0(), CUBE_ATLAS_SPRITE.getU1(),
                CUBE_ATLAS_SPRITE.getV1(), CUBE_ATLAS_SPRITE.getV0(),
                combinedLight, color, alpha);
        matrixStack.popPose();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, Player player) {
        if (player.level().isClientSide) {
            PulseLengthenerGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        }
        return true;
    }

    @Override
    public boolean hasActivation() {
        return true;
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        var backNeighbor = cellPos.getNeighbor(Side.BACK);
        int input = 0;
        if (backNeighbor != null) {
            input = Math.max(backNeighbor.getWeakRsOutput(), backNeighbor.getStrongRsOutput());
        }

        if (input != targetPower) {
            targetPower = input;
        }
        return false;
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            return true;
        }

        if (targetPower > 0) {
            if (!active || currentPower != targetPower) {
                currentPower = targetPower;
                tickCounter = maxTicks;
                active = true;
                return true;
            } else {
                tickCounter = maxTicks; // Reset timer while powered
                return false;
            }
        }

        if (active) {
            if (tickCounter > 0) {
                tickCounter--;
                return false; // Keep outputting the same power
            } else {
                currentPower = 0;
                active = false;
                return true; // Power turned off
            }
        }

        return false;
    }

    @Override
    public int getWeakRsOutput(Side outputDirection) {
        if (outputDirection == Side.FRONT) {
            return invert ? 15 - currentPower : currentPower;
        }
        return 0;
    }

    @Override
    public int getStrongRsOutput(Side outputDirection) {
        return getWeakRsOutput(outputDirection);
    }

    @Override
    public CompoundTag writeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("currentPower", currentPower);
        tag.putInt("tickCounter", tickCounter);
        tag.putInt("maxTicks", maxTicks);
        tag.putInt("targetPower", targetPower);
        tag.putBoolean("active", active);
        tag.putBoolean("invert", invert);
        return tag;
    }

    @Override
    public void readNBT(CompoundTag compoundNBT) {
        currentPower = compoundNBT.getInt("currentPower");
        tickCounter = compoundNBT.getInt("tickCounter");
        active = compoundNBT.getBoolean("active");
        if (compoundNBT.contains("maxTicks")) {
            maxTicks = compoundNBT.getInt("maxTicks");
        }
        if (compoundNBT.contains("invert")) {
            invert = compoundNBT.getBoolean("invert");
        }
        if (compoundNBT.contains("targetPower")) {
            targetPower = compoundNBT.getInt("targetPower");
        }
    }

    public int getMaxTicks() {
        return maxTicks;
    }

    public void setMaxTicks(int maxTicks) {
        if (maxTicks < 1) maxTicks = 1;
        this.maxTicks = maxTicks;
    }

    public boolean isInvert() {
        return invert;
    }

    public void setInvert(boolean invert) {
        this.invert = invert;
        this.dirty = true;
    }

    @Override
    public PanelCellVoxelShape getShape() {
        return PanelCellVoxelShape.QUARTERCELLSLAB;
    }
}
