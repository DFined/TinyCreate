package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.gui.PulseTimerGUI;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class TinyPulseTimer implements IPanelCell {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/repeater");
    public static final ResourceLocation CLOCK_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "item/clock_00");
    public static final TextureAtlasSprite CLOCK_SPRITE = RenderHelper.getSprite(CLOCK_TEXTURE);
    private int currentPower = 0;
    private int tickCounter = 0;
    private int intervalTicks = 20;
    private int durationTicks = 10;
    private boolean active = true;
    private boolean invert = false;
    private boolean dirty = true;
    private boolean isPowered = false;

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        VertexConsumer builder = buffer.getBuffer((double) alpha == (double) 1.0F ? RenderType.solid() : RenderType.translucent());
        TextureAtlasSprite sprite = RenderHelper.getSprite(TEXTURE);

        matrixStack.pushPose();
        matrixStack.translate(0, 0, 0.125f);
        matrixStack.scale(1f, 1f, 0.25f);
        RenderHelper.drawCube(matrixStack, builder, sprite, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();

        int color = 0xFFFFFFFF;
        matrixStack.pushPose();
        matrixStack.translate(0.25, 0.25, 0.125f + 0.001f);
        matrixStack.scale(0.5f, 0.5f, 1);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, 1,
                CLOCK_SPRITE.getU0(), CLOCK_SPRITE.getU1(),
                CLOCK_SPRITE.getV1(), CLOCK_SPRITE.getV0(),
                combinedLight, color, alpha);
        matrixStack.popPose();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, Player player) {
        if (player.level().isClientSide) {
            PulseTimerGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        }
        return true;
    }

    @Override
    public boolean hasActivation() {
        return true;
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        updatePowered(cellPos);
        return false;
    }

    private void updatePowered(PanelCellPos cellPos) {
        var backNeighbor = cellPos.getNeighbor(Side.BACK);
        int input = 0;
        if (backNeighbor != null) {
            input = Math.max(backNeighbor.getWeakRsOutput(), backNeighbor.getStrongRsOutput());
        }

        boolean newlyPowered = input > 0;
        if (newlyPowered != isPowered) {
            isPowered = newlyPowered;
            if (isPowered) {
                active = false;
                currentPower = 0;
                tickCounter = 0;
                dirty = true;
            } else {
                active = true;
                currentPower = 15;
                tickCounter = 0;
                dirty = true;
            }
        }
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            updatePowered(cellPos);
            return true; // We might have changed power state
        }
        
        if (isPowered) {
            return false;
        }

        tickCounter++;
        if (tickCounter < durationTicks) {
            if (currentPower != 15) {
                currentPower = 15;
                return true;
            }
        } else if (tickCounter < intervalTicks) {
            if (currentPower != 0) {
                currentPower = 0;
                return true;
            }
        } else {
            tickCounter = 0;
            if (currentPower != 15) {
                currentPower = 15;
                return true;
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
        tag.putInt("intervalTicks", intervalTicks);
        tag.putInt("durationTicks", durationTicks);
        tag.putBoolean("active", active);
        tag.putBoolean("invert", invert);
        tag.putBoolean("isPowered", isPowered);
        return tag;
    }

    @Override
    public void readNBT(CompoundTag compoundNBT) {
        currentPower = compoundNBT.getInt("currentPower");
        tickCounter = compoundNBT.getInt("tickCounter");
        active = compoundNBT.getBoolean("active");
        if (compoundNBT.contains("intervalTicks")) {
            intervalTicks = compoundNBT.getInt("intervalTicks");
        }
        if (compoundNBT.contains("durationTicks")) {
            durationTicks = compoundNBT.getInt("durationTicks");
        }
        if (compoundNBT.contains("invert")) {
            invert = compoundNBT.getBoolean("invert");
        }
        if (compoundNBT.contains("isPowered")) {
            isPowered = compoundNBT.getBoolean("isPowered");
        }
    }

    public int getIntervalTicks() {
        return intervalTicks;
    }

    public void setIntervalTicks(int intervalTicks) {
        if (intervalTicks < 1) intervalTicks = 1;
        this.intervalTicks = intervalTicks;
    }

    public int getDurationTicks() {
        return durationTicks;
    }

    public void setDurationTicks(int durationTicks) {
        if (durationTicks < 1) durationTicks = 1;
        this.durationTicks = durationTicks;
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
