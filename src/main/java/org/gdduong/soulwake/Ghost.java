package org.gdduong.soulwake;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class Ghost {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(Soulwake.MOD_ID, "ghost");
    private static final AttachmentType<Boolean> ACTIVE = AttachmentRegistry.create(ID,
            builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly()));
    // Multiplying by zero lets the vanilla attribute minimum enforce exactly one HP.
    private static final AttributeModifier LIMIT = new AttributeModifier(ID, -1,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private Ghost() {}

    public static void register() {
        // Initialize the attachment on both sides before play starts.
    }

    public static boolean active(Player player) {
        return player != null && player.hasAttached(ACTIVE);
    }

    public static void update(ServerPlayer player, boolean ghost, boolean fragile) {
        if (active(player) == ghost && player.getAttribute(Attributes.MAX_HEALTH).hasModifier(ID) == fragile) return;
        if (ghost && !active(player)) player.setAttached(ACTIVE, true);
        if (!ghost && active(player)) player.removeAttached(ACTIVE);
        for (var key : java.util.List.of(Attributes.MAX_HEALTH, Attributes.MAX_ABSORPTION)) {
            var attribute = player.getAttribute(key);
            if (fragile && !attribute.hasModifier(ID)) attribute.addTransientModifier(LIMIT);
            if (!fragile && attribute.hasModifier(ID)) attribute.removeModifier(ID);
        }
        if (fragile) {
            player.removeEffect(MobEffects.REGENERATION);
            player.removeEffect(MobEffects.HEALTH_BOOST);
            player.removeEffect(MobEffects.ABSORPTION);
            if (player.getAbsorptionAmount() > 0) player.setAbsorptionAmount(0);
            if (player.getHealth() > 1) player.setHealth(1);
        }
    }
}
