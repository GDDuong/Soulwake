package org.gdduong.soulwake.client.events;

import net.fabricmc.api.ClientModInitializer;
import org.gdduong.soulwake.client.events.ClientEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import org.gdduong.soulwake.blocks.RevivalAltarBlock;
import org.gdduong.soulwake.client.guis.RevivalAltarGUI;

public class ClientEvents {

    public static void register() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {

            if (world.isClient()) {
                if (world.getBlockState(hitResult.getBlockPos()).getBlock() instanceof RevivalAltarBlock) {

                    MinecraftClient.getInstance().setScreen(new RevivalAltarGUI());
                    return ActionResult.SUCCESS;
                }
            }

            return ActionResult.PASS;
        });
    }
}