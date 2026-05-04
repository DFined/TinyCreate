package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.TinyCreate;
import com.dfined.minecraft.create.TinyRedstoneLink;
import com.simibubi.create.foundation.gui.menu.HeldItemGhostItemMenu;
import com.simibubi.create.foundation.item.ItemHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.List;

public class LinkMenu extends HeldItemGhostItemMenu {
    private final List<ItemStack> freqs;

    private final BlockPos pos;
    private final int cellIndex;
    private boolean isTransmitter;

    public LinkMenu(
            int containerId, Inventory playerInventory, ItemStack stack, BlockPos pos,
            int cellIndex, boolean isTransmitter, List<ItemStack> freqs
    ) {
        super(TinyCreate.LINK_MENU_TYPE.get(), containerId, playerInventory, stack);
        this.pos = pos;
        this.cellIndex = cellIndex;
        this.isTransmitter = isTransmitter;
        this.freqs = freqs;

        ItemContainerContents contents = ItemContainerContents.fromItems(freqs);
        ItemHelper.fillItemStackHandler(contents, ghostInventory);
    }

    public BlockPos getPos() {
        return pos;
    }

    public int getCellIndex() {
        return cellIndex;
    }

    public boolean isTransmitter() {
        return isTransmitter;
    }

    public void setTransmitter(boolean transmitter) {
        this.isTransmitter = transmitter;
    }

    public ResourceLocation getFreq1() {
        if (!ghostInventory.getStackInSlot(0).isEmpty()) {
            return BuiltInRegistries.ITEM.getKey(ghostInventory.getStackInSlot(0).getItem());
        }
        return ResourceLocation.parse("minecraft:air");
    }

    public ResourceLocation getFreq2() {
        if (!ghostInventory.getStackInSlot(1).isEmpty()) {
            return BuiltInRegistries.ITEM.getKey(ghostInventory.getStackInSlot(1).getItem());
        }
        return ResourceLocation.parse("minecraft:air");
    }

    @Override
    protected boolean allowRepeats() {
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    protected void addSlots() {
        // Player Inventory
        int leftCol = 8;
        int ySize = 166;


        for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            this.addSlot(new Slot(playerInventory, hotbarSlot, leftCol + hotbarSlot * 18, ySize - 24));
        }

        for (int playerInvRow = 0; playerInvRow < 3; playerInvRow++) {
            for (int playerInvCol = 0; playerInvCol < 9; playerInvCol++) {
                this.addSlot(new Slot(playerInventory, playerInvCol + playerInvRow * 9 + 9, leftCol + playerInvCol * 18, ySize - (4 - playerInvRow) * 18 - 10));
            }
        }

        this.addSlot(new SlotItemHandler(ghostInventory, 0, 44, 35));
        this.addSlot(new SlotItemHandler(ghostInventory, 1, 116, 35));
    }

    @Override
    protected void saveData(ItemStack contentHolder) {
        if (!player.level().isClientSide()) {
            BlockEntity te = player.level().getBlockEntity(pos);
            if (te instanceof PanelTile panelTile) {
                PanelCellPos cPos = PanelCellPos.fromIndex(panelTile, cellIndex);
                IPanelCell cell = cPos.getIPanelCell();
                if (cell instanceof TinyRedstoneLink link) {
                    ResourceLocation freq1 = getFreq1();
                    ResourceLocation freq2 = getFreq2();
                    link.updateFrequencies(freq1, freq2);
                    panelTile.flagSync();
                }
            }
        }
    }




    @Override
    protected ItemStackHandler createGhostInventory() {
        return new ItemStackHandler(2);
    }

    @Override
    protected boolean isInSlot(int index) {
        return false;
    }
}
