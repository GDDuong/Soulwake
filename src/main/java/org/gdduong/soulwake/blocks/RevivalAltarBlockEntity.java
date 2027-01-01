package org.gdduong.soulwake.blocks;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.gdduong.soulwake.RitualScene;
import org.gdduong.soulwake.Ghost;
import org.gdduong.soulwake.Soulwake;
import org.gdduong.soulwake.registry.ModBlocks;
import org.gdduong.soulwake.ritual.Encounter;
import org.gdduong.soulwake.ritual.Duel;
import org.gdduong.soulwake.ritual.Trials;

import java.util.Set;
import java.util.UUID;

public class RevivalAltarBlockEntity extends BlockEntity {
    private static final int OPENING = 50, REBIRTH = 60;
    private UUID caster, soul;
    private ItemStack offering = ItemStack.EMPTY;
    private Encounter encounter;
    private int elapsed;
    private ItemContainerContents oldOfferings;

    public RevivalAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.REVIVAL_ALTAR_BLOCK_ENTITY, pos, state);
    }

    public boolean isChanneling(ServerPlayer user) {
        return user.getUUID().equals(caster) && encounter != null;
    }

    public void begin(ServerPlayer user, InteractionHand usedHand) {
        ServerLevel world = user.level();
        returnOldOfferings(world);
        if (getBlockState().getValue(RevivalAltarBlock.SPENT)) {
            message(user, "spent");
            return;
        }
        if (caster != null || Soulwake.inRitual(user) || user.isSpectator() || !user.isAlive() || Duel.fighting(user)) return;
        returnOffering(world);
        ItemStack head = user.getItemInHand(usedHand);
        var profile = head.get(DataComponents.PROFILE);
        if (profile == null || !Soulwake.isDeathHead(head)) {
            message(user, "head_unknown");
            return;
        }
        ServerPlayer target = world.getServer().getPlayerList().getPlayer(profile.partialProfile().id());
        if (target == null) {
            message(user, "player_absent");
            return;
        }
        if (!eligible(user, target, head)) {
            message(user, "invalid_death");
            return;
        }
        var plan = Trials.choose(user, target);
        if (plan.isEmpty()) {
            message(user, "no_trials");
            return;
        }
        if (world.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL
                && plan.stream().anyMatch(t -> t != Trials.DUEL && t != Trials.BOUNTY)) {
            message(user, "peaceful");
            return;
        }
        offering = head.split(1);
        setChanged();
        encounter = new Encounter(user, worldPosition, offering, plan);
        caster = user.getUUID();
        soul = target.getUUID();
        elapsed = 0;
        user.setAttached(Soulwake.RITUAL, GlobalPos.of(world.dimension(), worldPosition));
        if (target == user) {
            Ghost.update(user, false, false);
            user.setHealth(user.getMaxHealth());
        }
        ServerPlayNetworking.send(user, new RitualScene(worldPosition, OPENING, false));
        world.playSound(null, worldPosition, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1, 0.6f);
        world.scheduleTick(worldPosition, ModBlocks.REVIVAL_ALTAR, 1);
    }

    private static boolean eligible(ServerPlayer user, ServerPlayer target, ItemStack head) {
        return target != null && target.isAlive() && Soulwake.isDeathHead(head)
                && Soulwake.matchesDeath(target, head)
                && (user == target ? Soulwake.isSoloReturn(user) : target.isSpectator());
    }

    public void advance(ServerLevel world) {
        if (caster == null) {
            returnOffering(world);
            return;
        }
        if (encounter != null) {
            var players = world.getServer().getPlayerList();
            ServerPlayer user = players.getPlayer(caster);
            ServerPlayer target = players.getPlayer(soul);
            if (user == null || !GlobalPos.of(world.dimension(), worldPosition).equals(user.getAttached(Soulwake.RITUAL))) {
                cancel(null, "interrupted");
                return;
            }
            if (user.level() != world || !user.isAlive() || user.isSpectator()
                    || !Soulwake.inRitual(user) || (encounter.dueling()
                    ? target == null || !target.isAlive() || !Soulwake.matchesDeath(target, offering)
                    : !eligible(user, target, offering))) {
                encounter.reward(user);
                cancel(user, "interrupted");
                return;
            }
            var result = encounter.tick(user, target, ++elapsed);
            if (result == Encounter.Result.RUNNING) {
                if (elapsed <= OPENING) animate(world);
                world.scheduleTick(worldPosition, ModBlocks.REVIVAL_ALTAR, 1);
                return;
            }
            if (result == Encounter.Result.FAILED) {
                cancel(user, "trial_failed");
                return;
            }
            boolean duel = encounter.dueling();
            encounter.close();
            encounter = null;
            elapsed = 0;
            boolean defended = result == Encounter.Result.CASTER_WINS;
            if (!revive(world, user, defended ? user : target, duel)) {
                cancel(user, "revival_failed");
                return;
            }
            if (defended) returnOffering(world);
            else offering = ItemStack.EMPTY;
            setChanged();
            if (duel && !defended) Soulwake.loseDuel(user);
        }
        elapsed++;
        animate(world);
        if (elapsed < REBIRTH) world.scheduleTick(worldPosition, ModBlocks.REVIVAL_ALTAR, 1);
        else caster = null;
    }

    private void cancel(ServerPlayer user, String reason) {
        if (encounter != null) encounter.close();
        encounter = null;
        caster = null;
        if (level instanceof ServerLevel world) returnOffering(world);
        if (user == null) return;
        user.removeAttached(Soulwake.RITUAL);
        ServerPlayNetworking.send(user, new RitualScene(worldPosition, 0, false));
        message(user, reason);
    }

    private boolean revive(ServerLevel world, ServerPlayer user, ServerPlayer target, boolean duel) {
        Vec3 spawn = Vec3.atBottomCenterOf(worldPosition.above());
        var bounds = target.getDimensions(Pose.STANDING).makeBoundingBox(spawn);
        if (!world.noCollision(target, bounds) || world.containsAnyLiquid(bounds)) return false;
        if (target.isSpectator()) target.setCamera(target);
        if (!target.teleportTo(world, spawn.x, spawn.y, spawn.z, Set.of(), target.getYRot(), 0, false)
                || (target.isSpectator() && !target.setGameMode(GameType.SURVIVAL))) return false;

        world.setBlock(worldPosition, getBlockState().setValue(RevivalAltarBlock.SPENT, true), Block.UPDATE_ALL);
        user.removeAttached(Soulwake.RITUAL);
        Soulwake.clearDeath(target);
        target.removeAllEffects();
        target.setHealth(target.getMaxHealth());
        target.getFoodData().setFoodLevel(20);
        target.getFoodData().setSaturation(5);
        target.clearFire();
        target.fallDistance = 0;
        world.playSound(null, worldPosition, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, 0.8f, 0.8f);
        world.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, spawn.x, spawn.y + 1, spawn.z, 65, 0.3, 0.6, 0.3, 0.25);
        RitualScene scene = new RitualScene(worldPosition, REBIRTH, true);
        ServerPlayNetworking.send(target, scene);
        if (user != target) ServerPlayNetworking.send(user, scene);
        Component announcement = duel
                ? Component.translatable("soulwake.message.duel_won", target.getDisplayName())
                : user == target
                ? Component.translatable("soulwake.message.returned", target.getDisplayName())
                : Component.translatable("soulwake.message.revived", user.getDisplayName(), target.getDisplayName());
        world.getServer().getPlayerList().broadcastSystemMessage(announcement, false);
        return true;
    }

    private void animate(ServerLevel world) {
        boolean rising = encounter == null;
        double t = elapsed / (double) (rising ? REBIRTH : OPENING);
        Vec3 center = Vec3.atBottomCenterOf(worldPosition.above());
        if (!rising && elapsed % 20 == 0) {
            world.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 1, (float) (0.6 + t));
        }
        for (int i = 0; i < 3; i++) {
            double angle = elapsed * 0.14 + i * 2 * Math.PI / 3;
            double radius = rising ? 0.45 + t * 1.6 : 1.9 - 1.75 * t;
            world.sendParticles(rising ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME,
                    center.x + Math.cos(angle) * radius, center.y + 0.1 + t * (rising ? 3 : 1.6),
                    center.z + Math.sin(angle) * radius, 1, 0, 0, 0, 0.01);
        }
    }

    private static void message(ServerPlayer user, String key) {
        user.sendOverlayMessage(Component.translatable("soulwake.message." + key));
    }

    private void returnOffering(ServerLevel world) {
        if (offering.isEmpty()) return;
        net.minecraft.world.Containers.dropItemStack(world, worldPosition.getX()+.5,
                worldPosition.getY()+1, worldPosition.getZ()+.5, offering);
        offering = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel world) {
            returnOffering(world);
            returnOldOfferings(world);
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public void setRemoved() {
        if (encounter != null) encounter.close();
        encounter = null;
        caster = null;
        super.setRemoved();
    }

    // Preserve offerings from worlds saved before the menu was retired.
    void returnOldOfferings(ServerLevel world) {
        if (oldOfferings == null) return;
        oldOfferings.nonEmptyItemCopyStream().forEach(stack ->
                net.minecraft.world.Containers.dropItemStack(world, worldPosition.getX() + 0.5,
                        worldPosition.getY() + 1, worldPosition.getZ() + 0.5, stack));
        oldOfferings = null;
        setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        if (!offering.isEmpty()) view.store("Offering", ItemStack.CODEC, offering);
        if (oldOfferings != null) view.store("Inventory", ItemContainerContents.CODEC, oldOfferings);
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        offering = view.read("Offering", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        oldOfferings = view.read("Inventory", ItemContainerContents.CODEC).orElse(null);
    }
}
