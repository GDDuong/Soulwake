package org.gdduong.soulwake.client;

import net.fabricmc.api.ClientModInitializer;
import org.gdduong.soulwake.client.events.ClientEvents;

public class SoulwakeClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientEvents.register();
    }
}
