package org.gdduong.soulwake.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.gdduong.soulwake.RitualScene;

public class SoulwakeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RitualScene.TYPE, (scene, context) ->
                RitualCamera.start(context.client(), scene));
    }
}
