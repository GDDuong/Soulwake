package org.gdduong.soulwake.blocks;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.gdduong.soulwake.registry.ModBlocks;
import org.gdduong.soulwake.registry.ModItems;
import org.gdduong.soulwake.screen.RevivalAltarScreenHandler;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class RevivalAltarBlockEntity extends BlockEntity implements Container, ExtendedMenuProvider<BlockPos> {

    private final NonNullList<ItemStack> stacks = NonNullList.withSize(2, ItemStack.EMPTY);
    private final Set<UUID> revivedPlayers = new HashSet<>();

    public RevivalAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.REVIVAL_ALTAR_BLOCK_ENTITY, pos, state);
    }

    public boolean hasRevived(UUID id) {
        return revivedPlayers.contains(id);
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new RevivalAltarScreenHandler(syncId, playerInventory, this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.soulwake.revival_altar");
    }

    public boolean tryRevive(ServerPlayer user) {
        if (!getItem(0).is(Items.PLAYER_HEAD)) return fail(user, "soulwake.message.no_head");
        if (!getItem(1).is(ModItems.SOUL_ESSENCE)) return fail(user, "soulwake.message.no_essence");

        ResolvableProfile profile = getItem(0).get(DataComponents.PROFILE);
        if (profile == null) return fail(user, "soulwake.message.head_unknown");

        UUID targetId = profile.partialProfile().id();
        if (hasRevived(targetId)) return fail(user, "soulwake.message.already_revived");

        ServerLevel world = (ServerLevel) getLevel();
        ServerPlayer target = world.getServer().getPlayerList().getPlayer(targetId);
        if (target == null) return fail(user, "soulwake.message.player_absent");
        if (!target.isSpectator()) return fail(user, "soulwake.message.player_alive");

        getItem(0).shrink(1);
        getItem(1).shrink(1);
        revivedPlayers.add(targetId);
        setChanged();

        Vec3 spawn = Vec3.atCenterOf(this.worldPosition);

        target.setGameMode(GameType.SURVIVAL);
        target.teleportTo(world, spawn.x, this.worldPosition.getY() + 1, spawn.z,
                java.util.Set.of(), target.getYRot(), target.getXRot(), false);
        target.getInventory().clearContent();
        target.removeAllEffects();
        target.setHealth(target.getMaxHealth());
        target.getFoodData().setFoodLevel(20);
        target.getFoodData().setSaturation(5.0f);
        target.clearFire();
        target.fallDistance = 0.0f;

        world.sendParticles(ParticleTypes.SOUL, spawn.x, spawn.y + 0.8, spawn.z, 30, 0.4, 0.6, 0.4, 0.02);
        world.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE, target.getSoundSource(), 1.0f, 1.0f);

        user.sendOverlayMessage(Component.translatable("soulwake.message.revived_user", target.getName().getString()).withStyle(ChatFormatting.GREEN));
        target.sendOverlayMessage(Component.translatable("soulwake.message.revived_target").withStyle(ChatFormatting.LIGHT_PURPLE));
        return true;
    }

    private static boolean fail(ServerPlayer user, String key) {
        user.sendOverlayMessage(Component.translatable(key).withStyle(ChatFormatting.RED));
        return false;
    }

    @Override
    protected void saveAdditional(ValueOutput view) {
        super.saveAdditional(view);
        view.store("Inventory", ItemContainerContents.CODEC, ItemContainerContents.fromItems(this.stacks));
        view.store("RevivedPlayers", Codec.STRING.listOf(),
                this.revivedPlayers.stream().map(UUID::toString).toList());
    }

    @Override
    protected void loadAdditional(ValueInput view) {
        super.loadAdditional(view);
        view.read("Inventory", ItemContainerContents.CODEC)
                .ifPresent(contents -> contents.copyInto(this.stacks));
        this.revivedPlayers.clear();
        view.read("RevivedPlayers", Codec.STRING.listOf())
                .ifPresent(ids -> ids.forEach(id -> this.revivedPlayers.add(UUID.fromString(id))));
    }

    @Override
    public int getContainerSize() {
        return 2;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.stacks.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = this.stacks.get(slot).split(amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = this.stacks.get(slot);
        this.stacks.set(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        stack.setCount(Math.min(stack.getCount(), getMaxStackSize()));
        this.stacks.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(
                this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        this.stacks.clear();
    }
}
