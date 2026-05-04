package com.dfined.minecraft.create;

import com.dfined.minecraft.create.gui.RedstoneLinkGUI;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = TinyCreate.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TinyCreateClient {
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(TinyCreate.LINK_MENU_TYPE.get(), RedstoneLinkGUI::new);
    }
}
