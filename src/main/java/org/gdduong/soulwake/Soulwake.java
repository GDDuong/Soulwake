package org.gdduong.soulwake;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import org.gdduong.soulwake.registry.ModBlocks;
import org.gdduong.soulwake.registry.ModItems;
import org.gdduong.soulwake.registry.ModScreenHandlers;

import java.util.UUID;

public class Soulwake implements ModInitializer {

    public static final String MOD_ID = "soulwake";
    private static final String DEATH_KEY = "soulwake:death_id";
    private static final AttachmentType<String> DEATH = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(MOD_ID, "death_id"),
            builder -> builder.persistent(Codec.STRING).copyOnDeath());

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
        ModItems.registerModItems();
        ModScreenHandlers.registerScreenHandlers();

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                dropPlayerHead(player);
            }
        });

        // Hardcore sets spectator mode after the respawn callback has run.
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> {
            if (!alive && !player.level().getServer().isHardcore()) {
                clearDeath(player);
            }
        });

        // Also retire the record when an admin restores a spectator to play.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isAlive() && !player.isSpectator() && player.hasAttached(DEATH)) {
                    clearDeath(player);
                }
            }
        });

        // Picking up and dropping a head creates a new item entity.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof ItemEntity item && isDeathHead(item.getItem())) {
                item.setUnlimitedLifetime();
            }
        });
    }

    private static void dropPlayerHead(ServerPlayer player) {
        String id = UUID.randomUUID().toString();
        player.setAttached(DEATH, id);
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, ResolvableProfile.createResolved(player.getGameProfile()));
        head.set(DataComponents.CUSTOM_DATA, CustomData.EMPTY.update(tag -> {
            tag.putString(DEATH_KEY, id);
            tag.store(HeadRecovery.ORIGIN, GlobalPos.CODEC, GlobalPos.of(player.level().dimension(), player.blockPosition()));
        }));
        player.drop(head, true, Prediction.SERVER_ONLY);
    }

    public static boolean isDeathHead(ItemStack stack) {
        return stack.is(Items.PLAYER_HEAD) && !deathId(stack).isEmpty();
    }

    private static String deathId(ItemStack head) {
        return head.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(DEATH_KEY, "");
    }

    public static boolean matchesDeath(ServerPlayer player, ItemStack head) {
        String id = player.getAttached(DEATH);
        return id != null && id.equals(deathId(head));
    }

    public static void clearDeath(ServerPlayer player) {
        player.removeAttached(DEATH);
    }
}
