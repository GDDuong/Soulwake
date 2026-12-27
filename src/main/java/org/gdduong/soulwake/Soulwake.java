package org.gdduong.soulwake;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.gdduong.soulwake.registry.ModBlocks;
import org.gdduong.soulwake.registry.ModItems;
import org.gdduong.soulwake.registry.ModScreenHandlers;

public class Soulwake implements ModInitializer {

    public static final String MOD_ID = "soulwake";

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
        ModItems.registerModItems();
        ModScreenHandlers.registerScreenHandlers();

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player) {
                dropPlayerHead(player);
            }
            return true;
        });
    }

    private static void dropPlayerHead(ServerPlayer player) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(player.getGameProfile()));
        player.drop(head, true, Prediction.SERVER_ONLY);
    }
}
