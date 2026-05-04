package com.dfined.minecraft.create.integration;

import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.setup.Registration;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class TinyRedstoneSchematicIntegration {

    public static void register() {
        SafeNbtWriterRegistry.REGISTRY.register(
                Registration.REDSTONE_PANEL_TILE.get(),
                (be, tag, registries) -> {
                    var fullData = be.saveWithFullMetadata(registries);
                    tag.merge(fullData);
                }
        );

        SchematicRequirementRegistries.BLOCK_ENTITIES.register(
                Registration.REDSTONE_PANEL_TILE.get(), TinyRedstoneSchematicIntegration::getRequirement);
    }

    public static ItemRequirement getRequirement(BlockEntity blockEntity, BlockState blockState) {
        var panel = (PanelTile) blockEntity;
        var cellPositions = panel.getCellPositions();

        Map<Item, Integer> cost = new HashMap<>();
        for (var cellPos : cellPositions) {
            var cell = panel.getIPanelCell(cellPos);
            if (cell == null) continue;
            var item = PanelBlock.getItemByIPanelCell(cell.getClass());
            cost.compute(item, (k, v) -> v == null ? 1 : v + 1);
        }
        return new ItemRequirement(cost.entrySet().stream()
                .map(
                        (entry) -> new ItemRequirement.StackRequirement(
                                new ItemStack(entry.getKey(), entry.getValue()), ItemRequirement.ItemUseType.CONSUME
                        )
                )
                .toList());
    }
}
