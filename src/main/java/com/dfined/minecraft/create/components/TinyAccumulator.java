package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.AccumulatorGUI;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class TinyAccumulator implements IPanelCell {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/repeater");
    public static final ResourceLocation REDSTONE_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/redstone_block");
    private int currentPower = 0;
    private int tickCounter = 0;
    private int maxTicks = 20;
    private boolean invert = false;
    private boolean dirty = false;
    private boolean increment = false;
    private boolean decrement = false;

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        VertexConsumer builder = buffer.getBuffer((double) alpha == (double) 1.0F ? RenderType.solid() : RenderType.translucent());
        TextureAtlasSprite sprite = RenderHelper.getSprite(TEXTURE);
        TextureAtlasSprite redstoneSprite = RenderHelper.getSprite(REDSTONE_TEXTURE);

        matrixStack.pushPose();
        matrixStack.translate(0, 0, 0.125);
        matrixStack.scale(1f, 1f, 0.25f);
        RenderHelper.drawCube(matrixStack, builder, sprite, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();

        matrixStack.pushPose();
        matrixStack.translate(0.375f, 0.375f, 0.3f);
        matrixStack.scale(0.25f, 0.25f, 0.25f);
        RenderHelper.drawCube(matrixStack, builder, redstoneSprite, combinedLight, 0xFFFFFFFF, alpha);
        matrixStack.popPose();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, Player player) {
        if (player.level().isClientSide) {
            AccumulatorGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        }
        return true;
    }

    @Override
    public boolean hasActivation() {
        return true;
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        boolean newIncrement = false;
        boolean newDecrement = false;

        var backNeighbor = cellPos.getNeighbor(Side.BACK);
        if (backNeighbor != null) {
            if (Math.max(backNeighbor.getWeakRsOutput(), backNeighbor.getStrongRsOutput()) > 0) {
                newIncrement = true;
            }
        }

        var leftNeighbor = cellPos.getNeighbor(Side.LEFT);
        if (leftNeighbor != null) {
            if (Math.max(leftNeighbor.getWeakRsOutput(), leftNeighbor.getStrongRsOutput()) > 0) {
                newDecrement = true;
            }
        }

        var rightNeighbor = cellPos.getNeighbor(Side.RIGHT);
        if (rightNeighbor != null) {
            if (Math.max(rightNeighbor.getWeakRsOutput(), rightNeighbor.getStrongRsOutput()) > 0) {
                newDecrement = true;
            }
        }

        if (newIncrement != increment || newDecrement != decrement) {
            increment = newIncrement;
            decrement = newDecrement;
            return false; // state internally changed, but output not yet
        }
        return false;
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            return true;
        }

        // Only act if there's a clear signal and tickCounter is zero
        if (tickCounter > 0) {
            tickCounter--;
            return false;
        }

        if (increment && !decrement && currentPower < 15) {
            currentPower++;
            tickCounter = maxTicks;
            return true;
        } else if (decrement && !increment && currentPower > 0) {
            currentPower--;
            tickCounter = maxTicks;
            return true;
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
        tag.putBoolean("invert", invert);
        tag.putBoolean("increment", increment);
        tag.putBoolean("decrement", decrement);
        return tag;
    }

    @Override
    public void readNBT(CompoundTag compoundNBT) {
        currentPower = compoundNBT.getInt("currentPower");
        tickCounter = compoundNBT.getInt("tickCounter");
        if (compoundNBT.contains("maxTicks")) {
            maxTicks = compoundNBT.getInt("maxTicks");
        }
        if (compoundNBT.contains("invert")) {
            invert = compoundNBT.getBoolean("invert");
        }
        if (compoundNBT.contains("increment")) {
            increment = compoundNBT.getBoolean("increment");
        }
        if (compoundNBT.contains("decrement")) {
            decrement = compoundNBT.getBoolean("decrement");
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
