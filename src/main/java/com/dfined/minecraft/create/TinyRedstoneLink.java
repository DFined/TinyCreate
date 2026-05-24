package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.LinkMenu;
import com.dfined.minecraft.create.integration.RedstoneLinkInterface;
import com.dfined.minecraft.create.integration.RedstoneLinkProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;

public class TinyRedstoneLink implements IPanelCell, IPanelCellInfoProvider {
    private final RedstoneLinkProvider linkProvider;
    private boolean dirty = true;
    private int lastOutput = -1;

    public TinyRedstoneLink() {
        linkProvider = new RedstoneLinkProvider(
                RedstoneLinkNetworkHandler.Frequency.of(ItemStack.EMPTY), RedstoneLinkNetworkHandler.Frequency.of(ItemStack.EMPTY), false
        );
    }

    public static ResourceLocation TEXTURE_BASE = ResourceLocation.fromNamespaceAndPath("minecraft", "block/stripped_spruce_log");
    public static ResourceLocation TEXTURE_AERIAL = ResourceLocation.fromNamespaceAndPath("minecraft", "block/iron_block");
    public static ResourceLocation TEXTURE_LIGHT_ON = ResourceLocation.fromNamespaceAndPath("minecraft", "block/redstone_block");
    public static ResourceLocation TEXTURE_LIGHT_OFF = ResourceLocation.fromNamespaceAndPath("minecraft", "block/nether_bricks");

    public static ResourceLocation TEXTURE_LINK_RX = ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "block/tiny_link_rx"); // Placeholder
    public static ResourceLocation TEXTURE_LINK_TX = ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "block/tiny_link_tx"); // Placeholder

    public void render(PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay, float alpha) {
        VertexConsumer builder = buffer.getBuffer((double) alpha == (double) 1.0F ? RenderType.solid() : RenderType.translucent());
        TextureAtlasSprite spriteBase = RenderHelper.getSprite(TEXTURE_BASE);
        TextureAtlasSprite spriteAerial = RenderHelper.getSprite(TEXTURE_AERIAL);

        TextureAtlasSprite spriteLight = lastOutput > 0 ? RenderHelper.getSprite(TEXTURE_LIGHT_ON) : RenderHelper.getSprite(TEXTURE_LIGHT_OFF);

        TextureAtlasSprite spriteOverlay = this.linkProvider.isTransmitter() ? RenderHelper.getSprite(TEXTURE_LINK_TX) : RenderHelper.getSprite(TEXTURE_LINK_RX);

        float h = 0.25f;
        int color = 0xFFFFFFFF;

        // 1. Base Panel (1x1x0.25)
        matrixStack.pushPose();
        matrixStack.scale(1f, 1f, h);
        matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
        matrixStack.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(matrixStack, builder, spriteBase, combinedLight, color, alpha);
        matrixStack.popPose();

        // 2. Aerial in the corner (0.125 x 0.125 x 0.375) at corner (X: 0.875 to 1, Y: 0.875 to 1)
        matrixStack.pushPose();
        matrixStack.translate(0.875f, 0.875f, h); // move to back-right corner
        matrixStack.scale(0.125f, 0.125f, 0.375f);
        matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
        matrixStack.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(matrixStack, builder, spriteAerial, combinedLight, color, alpha);
        matrixStack.popPose();

        // 3. Red light at top of aerial (0.125 x 0.125 x 0.125)
        matrixStack.pushPose();
        matrixStack.translate(0.875f, 0.875f, h + 0.375f); // move on top of aerial
        matrixStack.scale(0.125f, 0.125f, 0.125f);
        matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
        matrixStack.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(matrixStack, builder, spriteLight, combinedLight, color, alpha);
        matrixStack.popPose();

        // 4. Sprite overlay in the center (0.5x0.5 flat on top of the base panel)
        matrixStack.pushPose();
        matrixStack.translate(0.5f, 0.5f, h + 0.01f); // Translate to absolute center of the top face
        matrixStack.translate(-0.25f, -0.25f, 0f); // Translate back by half the scale to center the 0.5x0.5 quad
        matrixStack.scale(0.5f, 0.5f, 1f); // Scale X and Y by 0.5
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, 1,
                spriteOverlay.getU0(), spriteOverlay.getU1(),
                spriteOverlay.getV1(), spriteOverlay.getV0(),
                combinedLight, color, alpha);
        matrixStack.popPose();
    }

    public boolean neighborChanged(PanelCellPos cellPos) {
        var level = cellPos.getPanelTile().getLevel();
        if (this.linkProvider.isTransmitter() && level != null && !level.isClientSide) {
            updatePowerState(cellPos);
        }
        return false;
    }

    public int getWeakRsOutput(Side outputDirection) {
        if (this.linkProvider.isTransmitter()) {
            return 0;
        }
        return linkProvider.getOptional().map(RedstoneLinkInterface::getLastStrength).orElse(0);
    }

    public int getStrongRsOutput(Side outputDirection) {
        return getWeakRsOutput(outputDirection);
    }

    public boolean needsSolidBase() {
        return true;
    }

    public boolean canAttachToBaseOnSide(Side side) {
        return side == Side.BOTTOM;
    }

    public Side getBaseSide() {
        return Side.BOTTOM;
    }

    public boolean tick(PanelCellPos cellPos) {
        if (linkProvider.isTransmitter()) {
            if (dirty) {
                updatePowerState(cellPos);
            }
        } else {
            var output = linkProvider.get(cellPos).getLastStrength();
            dirty = dirty || output != lastOutput;
            lastOutput = output;
        }
        var wasDirty = dirty;
        dirty = false;
        return wasDirty;
    }

    private void updatePowerState(PanelCellPos cellPos) {
        int input = Math.max(
                Math.max(getInputFrom(cellPos, Side.FRONT), getInputFrom(cellPos, Side.BACK)),
                Math.max(getInputFrom(cellPos, Side.LEFT), getInputFrom(cellPos, Side.RIGHT))
        );

        lastOutput = input;
        var linkInterface = this.linkProvider.get(cellPos);
        linkInterface.setReceivedStrength(input);
        linkInterface.forceUpdate();
    }

    private int getInputFrom(PanelCellPos cellPos, Side side) {
        var neighbor = cellPos.getNeighbor(side);
        if (neighbor == null) {
            return 0;
        }
        return Math.max(neighbor.getWeakRsOutput(), neighbor.getStrongRsOutput());
    }

    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, Player player) {
        PanelTile panelTile = cellPos.getPanelTile();
        if (panelTile.getLevel() != null && !panelTile.getLevel().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            var items = new ArrayList<ItemStack>();
            items.add(linkProvider.getFreq1());
            items.add(linkProvider.getFreq2());
            MenuProvider provider = new SimpleMenuProvider((id, inv, p) ->
                    new LinkMenu(id, inv, player.getMainHandItem(), panelTile.getBlockPos(), cellPos.getIndex(), linkProvider.isTransmitter(), items),
                    Component.literal("Redstone Link")
            );
            serverPlayer.openMenu(provider, buf -> {
                encode(buf, linkProvider.isTransmitter(), linkProvider.getFreq1(), linkProvider.getFreq2(), panelTile.getBlockPos(), cellPos.getIndex());
            });
        }
        return true;
    }

    public static void encode(RegistryFriendlyByteBuf buf, boolean isTransmitter, ItemStack freq1, ItemStack freq2, BlockPos pos, int index) {
        buf.writeBlockPos(pos);
        buf.writeInt(index);
        buf.writeBoolean(isTransmitter);
        buf.writeBoolean(freq1.isEmpty());
        if (!freq1.isEmpty()) {
            ItemStack.STREAM_CODEC.encode(buf, freq1);
        }
        buf.writeBoolean(freq2.isEmpty());
        if (!freq2.isEmpty()) {
            ItemStack.STREAM_CODEC.encode(buf, freq2);
        }
    }

    public static ItemStack readFreq(RegistryFriendlyByteBuf buf){
        var isEmpty = buf.readBoolean();
        if (isEmpty) {
            return ItemStack.EMPTY;
        }
        return ItemStack.STREAM_CODEC.decode(buf);
    }

    public boolean hasActivation() {
        return true;
    }

    public CompoundTag writeNBT() {
        CompoundTag nbt = new CompoundTag();
        nbt.putBoolean("isTransmitter", this.linkProvider.isTransmitter());
        if (!linkProvider.getFreq1().isEmpty()) {
            nbt.put("freq1", linkProvider.getFreq1().save(RegistryAccess.EMPTY));
        }
        if (!linkProvider.getFreq2().isEmpty()) {
            nbt.put("freq2", linkProvider.getFreq2().save(RegistryAccess.EMPTY));
        }
        nbt.putInt("lastPower", lastOutput);
        return nbt;
    }

    public void readNBT(CompoundTag compoundNBT) {
        boolean isTransmitter = compoundNBT.getBoolean("isTransmitter");
        ItemStack item1 = null;
        ItemStack item2 = null;
        if (compoundNBT.contains("freq1", Tag.TAG_STRING)) {
            item1 = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(compoundNBT.getString("freq1"))));
        } else {
            item1 = ItemStack.parseOptional(RegistryAccess.EMPTY, compoundNBT.getCompound("freq1"));
        }
        if (compoundNBT.contains("freq2", Tag.TAG_STRING)) {
            item2 = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(compoundNBT.getString("freq2"))));
        } else {
            item2 = ItemStack.parseOptional(RegistryAccess.EMPTY, compoundNBT.getCompound("freq2"));
        }
        RedstoneLinkNetworkHandler.Frequency freq1 = RedstoneLinkNetworkHandler.Frequency.of(item1);
        RedstoneLinkNetworkHandler.Frequency freq2 = RedstoneLinkNetworkHandler.Frequency.of(item2);

        linkProvider.updateFrequencies(freq1, freq2);
        linkProvider.setTransmitter(isTransmitter);
        lastOutput = compoundNBT.getInt("lastPower");
        dirty = true;
    }

    public void addInfo(IOverlayBlockInfo overlayBlockInfo, PanelTile panelTile, PosInPanelCell pos) {
        overlayBlockInfo.addText("Mode", this.linkProvider.isTransmitter() ? "Transmitter" : "Receiver");
        overlayBlockInfo.addText("Freq 1", this.linkProvider.getFreq1().getItem().toString());
        overlayBlockInfo.addText("Freq 2", this.linkProvider.getFreq2().getItem().toString());
    }

    public PanelCellVoxelShape getShape() {
        return PanelCellVoxelShape.QUARTERCELLSLAB;
    }

    public void updateFrequencies(ItemStack freq1, ItemStack freq2) {
        linkProvider.updateFrequencies(
                RedstoneLinkNetworkHandler.Frequency.of(freq1),
                RedstoneLinkNetworkHandler.Frequency.of(freq2)
        );
        dirty = true;
    }

    public void updateTransmitter(boolean isTransmitter) {
        linkProvider.setTransmitter(isTransmitter);
        dirty = true;
    }

    @Override
    public void onRemove(PanelCellPos cellPos) {
        IPanelCell.super.onRemove(cellPos);
        linkProvider.cleanUp();
    }
}
