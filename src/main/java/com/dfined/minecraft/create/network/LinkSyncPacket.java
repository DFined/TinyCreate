package com.dfined.minecraft.create.network;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.TinyRedstoneLink;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record LinkSyncPacket(BlockPos pos, int cellIndex, boolean isTransmitter, ResourceLocation freq1, ResourceLocation freq2) implements CustomPacketPayload {

    public static final Type<LinkSyncPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "link_sync"));

    public static final StreamCodec<FriendlyByteBuf, LinkSyncPacket> STREAM_CODEC =
            StreamCodec.of(LinkSyncPacket::write, LinkSyncPacket::read);

    public static LinkSyncPacket read(FriendlyByteBuf buf) {
        return new LinkSyncPacket(buf.readBlockPos(), buf.readInt(), buf.readBoolean(), buf.readResourceLocation(), buf.readResourceLocation());
    }

    public static void write(FriendlyByteBuf buf, LinkSyncPacket msg) {
        buf.writeBlockPos(msg.pos);
        buf.writeInt(msg.cellIndex);
        buf.writeBoolean(msg.isTransmitter);
        buf.writeResourceLocation(msg.freq1);
        buf.writeResourceLocation(msg.freq2);
    }

    public static void handle(LinkSyncPacket msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            BlockEntity te = ctx.player().level().getBlockEntity(msg.pos);
            if (te instanceof PanelTile panelTile) {
                PanelCellPos cellPos = PanelCellPos.fromIndex(panelTile, msg.cellIndex);
                IPanelCell cell = cellPos.getIPanelCell();
                if (cell instanceof TinyRedstoneLink link) {
                    link.updateTransmitter(msg.isTransmitter);
                    link.updateFrequencies(msg.freq1, msg.freq2);
                    panelTile.flagSync();
                }
            }
        });
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
