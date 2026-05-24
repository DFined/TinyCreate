package com.dfined.minecraft.create.integration;

import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class RedstoneLinkProvider {
    RedstoneLinkNetworkHandler.Frequency freq1;
    RedstoneLinkNetworkHandler.Frequency freq2;
    boolean transmitter;

    RedstoneLinkInterface linkInterface = null;

    public RedstoneLinkProvider(
            RedstoneLinkNetworkHandler.Frequency freq1, RedstoneLinkNetworkHandler.Frequency freq2, boolean transmitter
    ) {
        this.freq1 = freq1;
        this.freq2 = freq2;
        this.transmitter = transmitter;
    }

    public RedstoneLinkInterface get(PanelCellPos cellPos) {
        if (linkInterface != null){
            return linkInterface;
        }
        var tile = cellPos.getPanelTile();
        if (tile.getLevel() == null) {
            throw new IllegalArgumentException("Cannot get link from null spatial data");
        }
        var level = tile.getLevel();
        var blockPos = tile.getBlockPos();
        linkInterface = new RedstoneLinkInterface(level, blockPos, freq1, freq2, transmitter);
        return linkInterface;
    }


    public void updateFrequencies(RedstoneLinkNetworkHandler.Frequency freq1, RedstoneLinkNetworkHandler.Frequency freq2) {
        if (linkInterface == null){
            this.freq1 = freq1;
            this.freq2 = freq2;
        } else {
            linkInterface.updateFrequencies(freq1, freq2);
        }
    }

    public ItemStack getFreq1() {
        return (linkInterface == null ? this.freq1 : linkInterface.getFreq1()).getStack();
    }

    public ItemStack getFreq2() {
        return (linkInterface == null ? this.freq2 : linkInterface.getFreq2()).getStack();
    }


    public void cleanUp() {
        if (linkInterface != null){
            linkInterface.cleanUp();
        }
    }

    public boolean isTransmitter() {
        return linkInterface == null ? this.transmitter : linkInterface.transmitter;
    }

    public void setTransmitter(boolean isTransmitter) {
        if (linkInterface != null){
            linkInterface.transmitter = isTransmitter;
        } else {
            this.transmitter = isTransmitter;
        }
    }

    public Optional<RedstoneLinkInterface> getOptional() {
        return Optional.ofNullable(linkInterface);
    }
}
