package org.gdduong.soulwake.ritual;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.gdduong.soulwake.Soulwake;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class Duel {
    private static final Map<UUID, Duel> active = new HashMap<>();
    private static final net.fabricmc.fabric.api.attachment.v1.AttachmentType<Boolean> BORROWED =
            AttachmentRegistry.createPersistent(Identifier.fromNamespaceAndPath("soulwake", "borrowed_life"), Codec.BOOL);
    private final ServerPlayer caster, ghost;
    private final GlobalPos origin;
    private final Map<UUID, Integer> nextStrike = new HashMap<>();
    int casterHits, ghostHits;
    private boolean closed;

    static Duel start(ServerPlayer user, ServerPlayer target, Vec3 center) {
        if (fighting(user) || fighting(target) || !target.isSpectator()) return null;
        var duel = new Duel(user, target);
        target.setCamera(target);
        target.setAttached(BORROWED, true);
        if (!target.teleportTo(user.level(), center.x, center.y + 1, center.z, Set.of(), 180, 0, false)
                || !target.setGameMode(GameType.ADVENTURE)) {
            duel.close();
            return null;
        }
        active.put(user.getUUID(), duel);
        active.put(target.getUUID(), duel);
        return duel;
    }

    private Duel(ServerPlayer user, ServerPlayer target) {
        caster = user;
        ghost = target;
        origin = GlobalPos.of(target.level().dimension(), target.blockPosition());
    }

    public static boolean fighting(ServerPlayer player) {
        return active.containsKey(player.getUUID());
    }

    public static void register() {
        ServerPlayerEvents.JOIN.register(player -> {
            if (player.hasAttached(BORROWED)) {
                player.setGameMode(GameType.SPECTATOR);
                player.removeAttached(BORROWED);
            }
        });
        ServerPlayerEvents.LEAVE.register(player -> {
            Duel duel = active.get(player.getUUID());
            if (duel != null) duel.close();
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) ->
                !(victim instanceof ServerPlayer p && fighting(p))
                && !(source.getEntity() instanceof ServerPlayer attacker && fighting(attacker)));
        UseItemCallback.EVENT.register((player, world, hand) ->
                player instanceof ServerPlayer p && fighting(p) ? InteractionResult.FAIL : InteractionResult.PASS);
        AttackEntityCallback.EVENT.register((player, world, hand, enemy, hit) -> {
            if (!(player instanceof ServerPlayer attacker)) return InteractionResult.PASS;
            Duel duel = active.get(attacker.getUUID());
            if (duel == null) return InteractionResult.PASS;
            if (enemy == (attacker == duel.caster ? duel.ghost : duel.caster)
                    && attacker.distanceToSqr(enemy) <= 12.25 && attacker.hasLineOfSight(enemy)) {
                duel.strike(attacker);
            }
            return InteractionResult.FAIL;
        });
    }

    private void strike(ServerPlayer attacker) {
        if (casterHits >= 5 || ghostHits >= 5 || attacker.tickCount < nextStrike.getOrDefault(attacker.getUUID(), 0)) return;
        nextStrike.put(attacker.getUUID(), attacker.tickCount + 12);
        if (attacker == caster) casterHits++; else ghostHits++;
        ServerPlayer victim = attacker == caster ? ghost : caster;
        victim.level().sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY() + 1, victim.getZ(), 16, .3, .4, .3, .1);
    }

    void close() {
        if (closed) return;
        closed = true;
        active.remove(caster.getUUID(), this);
        active.remove(ghost.getUUID(), this);
        ghost.setGameMode(GameType.SPECTATOR);
        ghost.removeAttached(BORROWED);
        var world = ghost.level().getServer().getLevel(origin.dimension());
        BlockPos pos = origin.pos();
        if (world != null && !ghost.isRemoved()) ghost.teleportTo(world, pos.getX()+.5, pos.getY(), pos.getZ()+.5,
                Set.of(), ghost.getYRot(), ghost.getXRot(), false);
    }
}
