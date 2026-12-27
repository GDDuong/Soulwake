package org.gdduong.soulwake.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;
import org.gdduong.soulwake.client.guis.RevivalAltarGUI;
import org.gdduong.soulwake.registry.ModScreenHandlers;

public class SoulwakeClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModScreenHandlers.REVIVAL_ALTAR, RevivalAltarGUI::new);
    }
}
