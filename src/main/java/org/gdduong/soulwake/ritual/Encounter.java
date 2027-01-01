package org.gdduong.soulwake.ritual;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.phys.Vec3;
import org.gdduong.soulwake.registry.ModItems;

import java.util.*;

import static net.minecraft.world.entity.EquipmentSlot.*;
import static org.gdduong.soulwake.ritual.Trials.*;

public final class Encounter {
    public enum Result { RUNNING, FAILED, REVIVE, CASTER_WINS }
    private static final String TEMP = "soulwake_trial";
    private final ServerLevel world;
    private final Vec3 center;
    private final List<Trials> plan;
    private final List<Mob> enemies = new ArrayList<>();
    private final Set<UUID> hunters = new HashSet<>();
    private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private final Display.ItemDisplay offering;
    private Trials event;
    private Duel duel;
    private int index, ticks, limit, wave, integrity, initialCount;
    private float healthPool;
    private boolean fallback, enraged;

    public static void register() {
        Duel.register();
        // Trial entities get tagged after spawning. Never restore an orphan from disk.
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if ((entity instanceof Mob || entity instanceof Display.ItemDisplay) && entity.entityTags().contains(TEMP)) {
                entity.discard();
            }
        });
    }

    public Encounter(ServerPlayer user, BlockPos pos, ItemStack head, List<Trials> plan) {
        world = user.level();
        center = Vec3.atBottomCenterOf(pos);
        this.plan = plan;
        offering = EntityTypes.ITEM_DISPLAY.create(world, EntitySpawnReason.TRIGGERED);
        offering.setItemStack(head.copy());
        offering.setPos(center.add(0, 1.8, 0));
        world.addFreshEntity(offering);
        offering.addTag(TEMP);
    }

    public boolean dueling() { return duel != null; }

    public Result tick(ServerPlayer user, ServerPlayer target, int age) {
        offering.setYRot(age * 4);
        offering.setPos(center.add(0, 1.9 + .15 * Math.sin(age * .1), 0));
        if (age < 50) return Result.RUNNING;
        if (event == null && ticks < 0) {
            if (++ticks % 20 == 0) user.sendOverlayMessage(Component.literal("Next: " + plan.get(index).title));
            return Result.RUNNING;
        }
        if (event == null && !start(user, target)) return Result.FAILED;
        ticks++;
        if (ticks % 10 == 1) {
            for (ServerPlayer p : List.copyOf(bar.getPlayers())) {
                if (p.level() != world || p.distanceToSqr(center) > 32*32) bar.removePlayer(p);
            }
            for (ServerPlayer p : world.players()) if (p.distanceToSqr(center) <= 32*32) bar.addPlayer(p);
        }
        double radius = event == KING ? Math.max(2.3, 7.5 - ticks / 130.0) : 8;
        if (ticks % 5 == 0) ring(radius);
        if (event == DUEL) {
            if (!Duel.fighting(target) || target.level() != world) return Result.FAILED;
            show(user.getName().getString() + " " + duel.casterHits + "  /  " + duel.ghostHits + " " + target.getName().getString(), 1f - (float) ticks/limit);
            if (duel.casterHits >= 5 || target.distanceToSqr(center) > 64) return Result.CASTER_WINS;
            if (duel.ghostHits >= 5) return Result.REVIVE;
            return ticks >= limit ? Result.FAILED : Result.RUNNING;
        }
        if (event == BOUNTY && !fallback) {
            show("Survive the hunt", 1f - (float) ticks/limit);
            if (hunters.stream().map(world.getServer().getPlayerList()::getPlayer)
                    .anyMatch(p -> p != null && p.level() == world && p.distanceToSqr(center) <= 24*24)) wave = 1;
            if (ticks < limit) return Result.RUNNING;
            if (wave != 0) return passed();
            fallback = true;
            ticks = 0;
            limit = 900;
            if (!spawn(user, "Soul Hunter", 16, Items.IRON_SWORD, false, 0)
                    || !spawn(user, "Soul Hunter", 16, Items.IRON_AXE, false, 3)) return Result.FAILED;
        }
        if (ticks >= limit || world.getDifficulty() == Difficulty.PEACEFUL) return Result.FAILED;
        if (enemies.stream().anyMatch(m -> m.isRemoved() && !m.isDeadOrDying())) return Result.FAILED;
        enemies.removeIf(LivingEntity::isDeadOrDying);
        if (enemies.isEmpty()) {
            if (event != STAND || wave == 3) return passed();
            if (!standWave(user)) return Result.FAILED;
        }
        float hp = 0;
        for (Mob mob : enemies) {
            hp += mob.getHealth();
            if (mob.level() != world || mob.distanceToSqr(center) > 18*18) return Result.FAILED;
            if (event == STAND && mob.getCustomName().getString().equals("Siegebreaker")) {
                mob.setTarget(null);
                if (ticks % 5 == 0) mob.getNavigation().moveTo(center.x, center.y, center.z, 1.15);
                if (mob.distanceToSqr(center) < 5 && ticks % 20 == 0 && --integrity <= 0) return Result.FAILED;
            } else if (ticks % 10 == 0) mob.setTarget(user);
            if (event == FORSAKEN) mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.27 + .045 * (initialCount - enemies.size()));
        }
        if (event == KING && ticks % 20 == 0 && user.position().subtract(center).horizontalDistance() > radius) {
            user.hurtServer(world, world.damageSources().magic(), 4);
        }
        if (event == CHAMPION && !enraged && hp <= healthPool / 2) {
            enraged = true;
            Mob boss = enemies.getFirst();
            boss.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.36);
            boss.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9);
            bar.setColor(BossEvent.BossBarColor.RED);
            world.sendParticles(ParticleTypes.FLAME, boss.getX(), boss.getY()+1, boss.getZ(), 45, .4,.5,.4,.03);
        }
        if (event == STAND) show("Wave " + wave + "/3 • Altar " + integrity + "/12", integrity / 12f);
        else show(enraged ? "Enraged" : event == KING ? "Stay inside the flames" : enemies.size() + " remaining", hp/healthPool);
        return Result.RUNNING;
    }

    private boolean start(ServerPlayer user, ServerPlayer target) {
        event = plan.get(index++);
        bar.setColor(BossEvent.BossBarColor.PURPLE);
        wave = 0;
        healthPool = 0;
        integrity = 12;
        limit = 1200;
        fallback = false;
        boolean started = switch (event) {
            case DOUBLE -> spawn(user, user.getName().getString() + "'s Echo", 30, Items.IRON_SWORD, false, 0);
            case FORSAKEN -> spawn(user, "Vanguard", 22, Items.IRON_AXE, false, 0)
                    && spawn(user, "Hunter", 14, Items.BOW, true, 2)
                    && spawn(user, "Assassin", 14, Items.IRON_SWORD, false, 4);
            case KING -> spawn(user, "Royal Guard", 24, Items.IRON_AXE, false, 1)
                    && spawn(user, "Royal Guard", 24, Items.IRON_AXE, false, 4);
            case STAND -> standWave(user);
            case CHAMPION -> spawn(user, event.title, 60, Items.DIAMOND_AXE, false, 0);
            case BOUNTY -> {
                limit = 20 * number("bounty.duration", 90, 10, 600);
                for (var hunter : hunters(user)) {
                    hunters.add(hunter.getUUID());
                    hunter.sendSystemMessage(Component.literal("Bounty: defeat " + user.getName().getString()
                            + " near " + BlockPos.containing(center).toShortString() + " within " + limit/20
                            + "s for " + number("bounty.reward", 3, 1, 64) + " Soul Essence."));
                }
                yield true;
            }
            case DUEL -> {
                limit = 20 * number("soul-duel.duration", 90, 10, 600);
                duel = Duel.start(user, target, center);
                if (duel == null) yield false;
                var rules = Component.translatable("soulwake.message.duel_rules");
                user.sendSystemMessage(rules);
                target.sendSystemMessage(rules);
                yield true;
            }
        };
        initialCount = enemies.size();
        return started;
    }

    private boolean standWave(ServerPlayer user) {
        wave++;
        return spawn(user, "Siegebreaker", 12 + wave*2, Items.STONE_AXE, false, wave)
                && spawn(user, "Warden's Blade", 12 + wave*2, Items.STONE_SWORD, false, wave+3);
    }

    private boolean spawn(ServerPlayer user, String name, int hp, net.minecraft.world.item.Item weapon, boolean ranged, int slot) {
        if (world.getDifficulty() == Difficulty.PEACEFUL) return false;
        Mob mob = (ranged ? EntityTypes.SKELETON : EntityTypes.HUSK).create(world, EntitySpawnReason.TRIGGERED);
        if (mob == null) return false;
        boolean placed = false;
        for (int i=0; i<24 && !placed; i++) {
            double angle = slot * Math.PI/3 + i * Math.PI/12;
            BlockPos pos = BlockPos.containing(center.add(Math.sin(angle)*5, 0, Math.cos(angle)*5));
            for (int y : new int[]{0, 1, -1}) {
                BlockPos feet = pos.offset(0,y,0);
                mob.setPos(Vec3.atBottomCenterOf(feet));
                if (world.getBlockState(feet.below()).isFaceSturdy(world, feet.below(), Direction.UP)
                        && world.noCollision(mob) && !world.containsAnyLiquid(mob.getBoundingBox())
                        && mob.distanceToSqr(user) > 4 && enemies.stream().noneMatch(other -> other.distanceToSqr(mob) < 2)) {
                    placed = true;
                    break;
                }
            }
        }
        if (!placed) return false;
        mob.setCustomName(Component.literal(name));
        mob.setCustomNameVisible(true);
        mob.setCanPickUpLoot(false);
        mob.setPersistenceRequired();
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
        mob.setHealth(hp);
        mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(event == DOUBLE ? .33 : .27);
        if (!ranged) mob.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(event == CHAMPION ? 7 : 4);
        if (event == KING) mob.getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(2);
        mob.setItemSlot(MAINHAND, new ItemStack(weapon));
        mob.setItemSlot(HEAD, new ItemStack(Items.IRON_HELMET));
        if (event == DOUBLE) {
            ItemStack mask = new ItemStack(Items.PLAYER_HEAD);
            mask.set(DataComponents.PROFILE, ResolvableProfile.createResolved(user.getGameProfile()));
            mob.setItemSlot(HEAD, mask);
            for (var part : List.of(CHEST, LEGS, FEET, MAINHAND, OFFHAND)) {
                var worn = user.getItemBySlot(part);
                if (!worn.isEmpty() && !worn.is(Items.PLAYER_HEAD)) mob.setItemSlot(part, new ItemStack(worn.getItem()));
            }
        }
        if (event == CHAMPION) {
            mob.setItemSlot(HEAD, new ItemStack(Items.NETHERITE_HELMET));
            mob.setItemSlot(CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            mob.setItemSlot(LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
            mob.setGlowingTag(true);
        }
        for (var part : EquipmentSlot.values()) mob.setDropChance(part, 0);
        mob.setTarget(user);
        if (!world.addFreshEntity(mob)) return false;
        mob.addTag(TEMP);
        enemies.add(mob);
        healthPool += hp;
        return true;
    }

    private void ring(double radius) {
        for (int i=0;i<40;i++) {
            double angle = Math.PI*i/20;
            world.sendParticles(event == KING ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME,
                    center.x+Math.cos(angle)*radius, center.y+.15, center.z+Math.sin(angle)*radius, 1,0,0,0,0);
        }
    }

    private void show(String detail, float progress) {
        bar.setName(Component.literal(index + "/" + plan.size() + " • " + event.title + " • " + detail
                + " • " + (limit - ticks + 19)/20 + "s"));
        bar.setProgress(Math.clamp(progress, 0, 1));
    }

    private Result passed() {
        bar.removeAllPlayers();
        if (index == plan.size()) return Result.REVIVE;
        event = null;
        ticks = -60;
        return Result.RUNNING;
    }

    public void reward(ServerPlayer caster) {
        if (event == BOUNTY && !fallback && caster.isDeadOrDying()
                && caster.getKillCredit() instanceof ServerPlayer killer && hunters.contains(killer.getUUID())) {
            ItemStack prize = new ItemStack(ModItems.SOUL_ESSENCE, number("bounty.reward", 3, 1, 64));
            if (!killer.addItem(prize)) killer.drop(prize, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
    }

    public void close() {
        if (duel != null) duel.close();
        bar.removeAllPlayers();
        offering.discard();
        for (Mob mob : enemies) mob.discard();
        enemies.clear();
    }
}
