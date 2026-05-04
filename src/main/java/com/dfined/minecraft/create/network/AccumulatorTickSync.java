package com.dfined.minecraft.create.network;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.components.TinyAccumulator;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record AccumulatorTickSync(BlockPos pos, int cellIndex, int maxTicks, boolean invert) implements CustomPacketPayload {

    public static final Type<AccumulatorTickSync> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "accumulator_tick_sync"));

    public static final StreamCodec<FriendlyByteBuf, AccumulatorTickSync> STREAM_CODEC =
            StreamCodec.of(AccumulatorTickSync::write, AccumulatorTickSync::read);

    public static AccumulatorTickSync read(FriendlyByteBuf buf) {
        return new AccumulatorTickSync(buf.readBlockPos(), buf.readInt(), buf.readInt(), buf.readBoolean());
    }

    public static void write(FriendlyByteBuf buf, AccumulatorTickSync msg) {
        buf.writeBlockPos(msg.pos);
        buf.writeInt(msg.cellIndex);
        buf.writeInt(msg.maxTicks);
        buf.writeBoolean(msg.invert);
    }

    public static void handle(AccumulatorTickSync msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            BlockEntity te = ctx.player().level().getBlockEntity(msg.pos);
            if (te instanceof PanelTile panelTile) {
                PanelCellPos cellPos = PanelCellPos.fromIndex(panelTile, msg.cellIndex);
                IPanelCell cell = cellPos.getIPanelCell();
                if (cell instanceof TinyAccumulator accumulator) {
                    accumulator.setMaxTicks(msg.maxTicks);
                    accumulator.setInvert(msg.invert);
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
