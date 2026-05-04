package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

public class TinyEightSegment implements IPanelCell, IPanelCellInfoProvider {

    private int powerLevel = 0;
    
    // Use an existing flat texture for the background of the screen
    public static ResourceLocation TEXTURE_BG = ResourceLocation.fromNamespaceAndPath("minecraft", "block/smooth_stone");
    public static final ResourceLocation[] TEXTURES = new ResourceLocation[16];
    public static final List<TextureAtlasSprite> SPRITES = new ArrayList<>();
    static {
        for (int i = 0; i < 16; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "block/eight_segment_" + i);
        }
    }

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        VertexConsumer builder = buffer.getBuffer((double)alpha == (double)1.0F ? RenderType.solid() : RenderType.translucent());
        if (SPRITES.isEmpty()) {
            for (int i = 0; i < 16; i++) {
                SPRITES.add(RenderHelper.getSprite(TEXTURES[i]));
            }
        }
        TextureAtlasSprite sprite = RenderHelper.getSprite(TEXTURE_BG);
        TextureAtlasSprite spriteOverlay = SPRITES.get(powerLevel);

        float h = 0.125f;
        int color = 0xFFFFFFFF;
        
        // Draw a solid scaled cube using TinyBlock's exact transformation order
        matrixStack.pushPose();
        matrixStack.scale(1f, 1f, h); // Scale Z down to form a flat tile
        matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
        matrixStack.translate(-1f, -1f, 1f); 
        RenderHelper.drawCube(matrixStack, builder, sprite, combinedLight, color, alpha);
        matrixStack.popPose();

        // Draw the power level texture on the top face
        // We mirror it vertically by swapping the V coordinates of the sprite instead of scaling the matrix!
        // This avoids Minecraft's backface culling hiding the face.
        matrixStack.pushPose();
        matrixStack.translate(0, 0, h + 0.001f);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, 1, 
            spriteOverlay.getU0(), spriteOverlay.getU1(),
            spriteOverlay.getV1(), spriteOverlay.getV0(),
            combinedLight, color, alpha);
        matrixStack.popPose();
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        PanelCellNeighbor rightNeighbor = cellPos.getNeighbor(Side.RIGHT);
        PanelCellNeighbor leftNeighbor = cellPos.getNeighbor(Side.LEFT);
        PanelCellNeighbor backNeighbor = cellPos.getNeighbor(Side.BACK);
        PanelCellNeighbor frontNeighbor = cellPos.getNeighbor(Side.FRONT);
        
        int r = rightNeighbor != null ? rightNeighbor.getWeakRsOutput() : 0;
        int l = leftNeighbor != null ? leftNeighbor.getWeakRsOutput() : 0;
        int b = backNeighbor != null ? backNeighbor.getWeakRsOutput() : 0;
        int f = frontNeighbor != null ? frontNeighbor.getWeakRsOutput() : 0;
        
        int maxPower = Math.max(Math.max(r, l), Math.max(b, f));
        
        if (this.powerLevel != maxPower) {
            this.powerLevel = maxPower;
            return true;
        }

        return false;
    }

    @Override
    public int getWeakRsOutput(Side outputDirection) {
        return 0;
    }

    @Override
    public int getStrongRsOutput(Side outputDirection) {
        return 0;
    }

    @Override
    public boolean needsSolidBase() {
        return true;
    }

    @Override
    public Side getBaseSide() {
        return Side.BOTTOM;
    }

    @Override
    public CompoundTag writeNBT() {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("powerLevel", this.powerLevel);
        return nbt;
    }

    @Override
    public void readNBT(CompoundTag compoundNBT) {
        this.powerLevel = compoundNBT.getInt("powerLevel");
    }

    @Override
    public void addInfo(IOverlayBlockInfo overlayBlockInfo, PanelTile panelTile, PosInPanelCell pos) {
        overlayBlockInfo.addText("Power Level", String.valueOf(this.powerLevel));
    }
    
    @Override
    public PanelCellVoxelShape getShape() {
        return new PanelCellVoxelShape(new Vector3d(0d,0d,0d),new Vector3d(1d,0.125d,1d));
    }
}
