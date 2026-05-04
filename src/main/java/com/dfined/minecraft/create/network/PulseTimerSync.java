package com.dfined.minecraft.create.network;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.components.TinyPulseTimer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record PulseTimerSync(BlockPos pos, int cellIndex, int durationTicks, int intervalTicks, boolean invert) implements CustomPacketPayload {

    public static final Type<PulseTimerSync> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TinyCreate.MODID, "pulse_timer_sync"));

    public static final StreamCodec<FriendlyByteBuf, PulseTimerSync> STREAM_CODEC =
            StreamCodec.of(PulseTimerSync::write, PulseTimerSync::read);

    public static PulseTimerSync read(FriendlyByteBuf buf) {
        return new PulseTimerSync(buf.readBlockPos(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean());
    }

    public static void write(FriendlyByteBuf buf, PulseTimerSync msg) {
        buf.writeBlockPos(msg.pos);
        buf.writeInt(msg.cellIndex);
        buf.writeInt(msg.durationTicks);
        buf.writeInt(msg.intervalTicks);
        buf.writeBoolean(msg.invert);
    }

    public static void handle(PulseTimerSync msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            BlockEntity te = ctx.player().level().getBlockEntity(msg.pos);
            if (te instanceof PanelTile panelTile) {
                PanelCellPos cellPos = PanelCellPos.fromIndex(panelTile, msg.cellIndex);
                IPanelCell cell = cellPos.getIPanelCell();
                if (cell instanceof TinyPulseTimer timer) {
                    timer.setDurationTicks(msg.durationTicks);
                    timer.setIntervalTicks(msg.intervalTicks);
                    timer.setInvert(msg.invert);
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
