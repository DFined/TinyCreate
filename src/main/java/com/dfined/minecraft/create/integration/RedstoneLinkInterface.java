package com.dfined.minecraft.create.integration;

import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.link.IRedstoneLinkable;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class RedstoneLinkInterface implements IRedstoneLinkable {
    Level world;
    BlockPos pos;
    BlockEntity blockEntity;

    RedstoneLinkNetworkHandler.Frequency freq1;
    RedstoneLinkNetworkHandler.Frequency freq2;
    boolean transmitter;
    int lastStrength;

    public RedstoneLinkInterface(Level world, BlockPos pos, RedstoneLinkNetworkHandler.Frequency freq1, RedstoneLinkNetworkHandler.Frequency freq2, boolean transmitter) {
        this.world = world;
        this.pos = pos;
        this.blockEntity = world.getBlockEntity(pos);
        this.transmitter = transmitter;
        updateFrequencies(freq1, freq2);
    }

    @Override
    public int getTransmittedStrength() {
        return transmitter ? lastStrength : 0;
    }

    @Override
    public void setReceivedStrength(int i) {
        lastStrength = i;
    }

    @Override
    public boolean isListening() {
        return !transmitter;
    }

    @Override
    public boolean isAlive() {
        Level level = world;
        BlockPos pos = this.getLocation();
        if (!level.isLoaded(pos)) {
            return false;
        } else {
            return level.getBlockEntity(pos) == this.blockEntity;
        }
    }

    @Override
    public Couple<RedstoneLinkNetworkHandler.Frequency> getNetworkKey() {
        return Couple.create(
                freq1,
                freq2
        );
    }


    @Override
    public BlockPos getLocation() {
        return pos;
    }

    public void updateFrequencies(RedstoneLinkNetworkHandler.Frequency freq1, RedstoneLinkNetworkHandler.Frequency freq2) {
        if (this.freq1 != null && this.freq2 != null) {
            Create.REDSTONE_LINK_NETWORK_HANDLER.removeFromNetwork(this.world, this);
        }
        this.freq1 = freq1;
        this.freq2 = freq2;
        Create.REDSTONE_LINK_NETWORK_HANDLER.addToNetwork(this.world, this);
        lastStrength = 0;
        forceUpdate();
    }

    public RedstoneLinkNetworkHandler.Frequency getFreq1() {
        return freq1;
    }

    public RedstoneLinkNetworkHandler.Frequency getFreq2() {
        return freq2;
    }

    public void cleanUp() {
        Create.REDSTONE_LINK_NETWORK_HANDLER.removeFromNetwork(this.world, this);
    }

    public int getLastStrength() {
        return lastStrength;
    }

    public void forceUpdate() {
        if (transmitter) {
            Create.REDSTONE_LINK_NETWORK_HANDLER.updateNetworkOf(this.world, this);
        } else {
            //Create only updates power for non-LinkBehaviour instances if a different component called the method
            //Its probably a bug, but we can work around for now
            var network = Create.REDSTONE_LINK_NETWORK_HANDLER.getNetworkOf(this.world, this);
            if (network.size() > 1) {
                for (var link : network) {
                    if (!link.equals(this)) {
                        Create.REDSTONE_LINK_NETWORK_HANDLER.updateNetworkOf(this.world, link);
                        break;
                    }
                }
            }
        }
    }
}
