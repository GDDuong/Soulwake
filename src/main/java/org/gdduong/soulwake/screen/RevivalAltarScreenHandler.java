package org.gdduong.soulwake.screen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.gdduong.soulwake.blocks.RevivalAltarBlockEntity;
import org.gdduong.soulwake.registry.ModItems;
import org.gdduong.soulwake.registry.ModScreenHandlers;

public class RevivalAltarScreenHandler extends AbstractContainerMenu {

    private final Container inventory;

    // Called on the client via the extended screen handler type
    public RevivalAltarScreenHandler(int syncId, Inventory playerInventory, BlockPos pos) {
        this(syncId, playerInventory, altarInventoryAt(playerInventory, pos));
    }

    private static Container altarInventoryAt(Inventory playerInventory, BlockPos pos) {
        if (playerInventory.player.level().getBlockEntity(pos) instanceof Container inventory) {
            return inventory;
        }
        return new SimpleContainer(2);
    }

    // Called on the server by the block entity's createMenu
    public RevivalAltarScreenHandler(int syncId, Inventory playerInventory, Container inventory) {
        super(ModScreenHandlers.REVIVAL_ALTAR, syncId);
        checkContainerSize(inventory, 2);
        this.inventory = inventory;
        inventory.startOpen(playerInventory.player);

        this.addSlot(new Slot(inventory, 0, 56, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.PLAYER_HEAD);
            }
        });
        this.addSlot(new Slot(inventory, 1, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.SOUL_ESSENCE);
            }
        });

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player instanceof ServerPlayer serverPlayer
                && this.inventory instanceof RevivalAltarBlockEntity altar) {
            altar.tryRevive(serverPlayer);
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);

        if (slot != null && slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();

            if (invSlot < 2) {
                if (!this.moveItemStackTo(originalStack, 2, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(originalStack, 0, 2, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (originalStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return newStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.inventory.stopOpen(player);
    }
}
