package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.items.PanelCellItem;
import com.dfined.minecraft.create.components.TinyAccumulator;
import com.dfined.minecraft.create.components.TinyInductor;
import com.dfined.minecraft.create.components.TinyPulseExtender;
import com.dfined.minecraft.create.components.TinyPulseTimer;
import com.dfined.minecraft.create.gui.LinkMenu;
import com.dfined.minecraft.create.integration.TinyRedstoneSchematicIntegration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(TinyCreate.MODID)
public class TinyCreate {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tinycreate";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Items which will all be registered under the "tinycreate" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "tinycreate" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU, MODID);

    public static final DeferredItem<Item> TINY_REDSTONE_LINK = ITEMS.register("tiny_redstone_link", PanelCellItem::new);
    public static final DeferredItem<Item> TINY_ANALOG_LEVER = ITEMS.register("tiny_analog_lever", PanelCellItem::new);
    public static final DeferredItem<Item> TINY_EIGHT_SEGMENT = ITEMS.register("tiny_eight_segment", PanelCellItem::new);
    public static final DeferredItem<Item> TINY_INDUCTOR = ITEMS.register("tiny_inductor", PanelCellItem::new);
    public static final DeferredItem<Item> TINY_ACCUMULATOR = ITEMS.register("tiny_accumulator", PanelCellItem::new);
    public static final DeferredItem<Item> TINY_PULSE_EXTENDER = ITEMS.register("tiny_pulse_extender", PanelCellItem::new);
    public static final DeferredItem<Item> TINY_PULSE_TIMER = ITEMS.register("tiny_pulse_timer", PanelCellItem::new);

    public static final DeferredHolder<MenuType<?>, MenuType<LinkMenu>> LINK_MENU_TYPE = MENU_TYPES.register("link_menu",
            () -> IMenuTypeExtension.create((windowId, inv, data) -> {
                var pos = data.readBlockPos();
                var cellIndex = data.readInt();
                var isTransmitter = data.readBoolean();
                var freq1 = ResourceLocation.parse(data.readUtf());
                var freq2 = ResourceLocation.parse(data.readUtf());
                var items = new java.util.ArrayList<ItemStack>();
                items.add(BuiltInRegistries.ITEM.containsKey(freq1) ? new ItemStack(BuiltInRegistries.ITEM.get(freq1)) : ItemStack.EMPTY);
                items.add(BuiltInRegistries.ITEM.containsKey(freq2) ? new ItemStack(BuiltInRegistries.ITEM.get(freq2)) : ItemStack.EMPTY);
                return new LinkMenu(windowId, inv, ItemStack.EMPTY, pos, cellIndex, isTransmitter, items);
            }));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TINYCREATE_TAB = CREATIVE_MODE_TABS.register("tinycreate_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.tinycreate")) //The language key for the title of your CreativeModeTab
            .icon(() -> TINY_REDSTONE_LINK.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(TINY_REDSTONE_LINK.get());
                output.accept(TINY_ANALOG_LEVER.get());
                output.accept(TINY_EIGHT_SEGMENT.get());
                output.accept(TINY_INDUCTOR.get());
                output.accept(TINY_ACCUMULATOR.get());
                output.accept(TINY_PULSE_EXTENDER.get());
                output.accept(TINY_PULSE_TIMER.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public TinyCreate(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        MENU_TYPES.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (TinyCreate) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        TinyRedstone.registerPanelCell(TinyRedstoneLink.class, TINY_REDSTONE_LINK.get());
        TinyRedstone.registerPanelCell(TinyAnalogLever.class, TINY_ANALOG_LEVER.get());
        TinyRedstone.registerPanelCell(TinyEightSegment.class, TINY_EIGHT_SEGMENT.get());
        TinyRedstone.registerPanelCell(TinyInductor.class, TINY_INDUCTOR.get());
        TinyRedstone.registerPanelCell(TinyAccumulator.class, TINY_ACCUMULATOR.get());
        TinyRedstone.registerPanelCell(TinyPulseExtender.class, TINY_PULSE_EXTENDER.get());
        TinyRedstone.registerPanelCell(TinyPulseTimer.class, TINY_PULSE_TIMER.get());

        event.enqueueWork(TinyRedstoneSchematicIntegration::register);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(TINY_REDSTONE_LINK);
            event.accept(TINY_ANALOG_LEVER);
            event.accept(TINY_EIGHT_SEGMENT);
            event.accept(TINY_INDUCTOR);
            event.accept(TINY_ACCUMULATOR);
            event.accept(TINY_PULSE_EXTENDER);
            event.accept(TINY_PULSE_TIMER);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
}
