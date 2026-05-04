package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.InductorGUI;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class TinyInductor implements IPanelCell {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/repeater");
    public static final ResourceLocation COPPER_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/copper_block");
    private int currentPower = 0;
    private int targetPower = 0;
    private int tickCounter = 0;
    private int maxTicks = 20;
    private boolean invert = false;
    private boolean dirty = true;

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        VertexConsumer builder = buffer.getBuffer((double) alpha == (double) 1.0F ? RenderType.solid() : RenderType.translucent());
        TextureAtlasSprite sprite = RenderHelper.getSprite(TEXTURE);
        TextureAtlasSprite copperSprite = RenderHelper.getSprite(COPPER_TEXTURE);

        // Base
        matrixStack.pushPose();
        matrixStack.translate(0, 0, 0.125);
        matrixStack.scale(1f, 1f, 0.125f);
        RenderHelper.drawCube(matrixStack, builder, sprite, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();

        // Bottom cube
        matrixStack.pushPose();
        matrixStack.translate(0.375f, 0.15f, 0.3f);
        matrixStack.scale(0.25f, 0.25f, 0.25f);
        RenderHelper.drawCube(matrixStack, builder, copperSprite, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();

        // Top cube
        matrixStack.pushPose();
        matrixStack.translate(0.375f, 0.55f, 0.3f);
        matrixStack.scale(0.25f, 0.25f, 0.25f);
        RenderHelper.drawCube(matrixStack, builder, copperSprite, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, Player player) {
        if (player.level().isClientSide) {
            InductorGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        }
        return true;
    }

    @Override
    public boolean hasActivation() {
        return true;
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        updateTarget(cellPos);
        return false;
    }

    private void updateTarget(PanelCellPos cellPos) {
        var bottomNeighbor = cellPos.getNeighbor(Side.BACK);
        int input = 0;
        if (bottomNeighbor != null) {
            input = Math.max(bottomNeighbor.getWeakRsOutput(), bottomNeighbor.getStrongRsOutput());
        }

        if (input != targetPower) {
            targetPower = input;
        }
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            updateTarget(cellPos);
            return true;
        }
        if (currentPower != targetPower) {
            tickCounter++;
            if (tickCounter >= maxTicks) {
                tickCounter = 0;
                if (currentPower < targetPower) {
                    currentPower++;
                } else {
                    currentPower--;
                }
                return true;
            }
        } else {
            tickCounter = 0;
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
        tag.putInt("targetPower", targetPower);
        tag.putInt("tickCounter", tickCounter);
        tag.putInt("maxTicks", maxTicks);
        tag.putBoolean("invert", invert);
        return tag;
    }

    @Override
    public void readNBT(CompoundTag compoundNBT) {
        currentPower = compoundNBT.getInt("currentPower");
        targetPower = compoundNBT.getInt("targetPower");
        tickCounter = compoundNBT.getInt("tickCounter");
        if (compoundNBT.contains("maxTicks")) {
            maxTicks = compoundNBT.getInt("maxTicks");
        }
        if (compoundNBT.contains("invert")) {
            invert = compoundNBT.getBoolean("invert");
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
