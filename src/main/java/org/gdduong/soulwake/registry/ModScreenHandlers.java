package org.gdduong.soulwake.registry;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import org.gdduong.soulwake.Soulwake;
import org.gdduong.soulwake.screen.RevivalAltarScreenHandler;

public class ModScreenHandlers {

    public static final MenuType<RevivalAltarScreenHandler> REVIVAL_ALTAR = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.fromNamespaceAndPath(Soulwake.MOD_ID, "revival_altar"),
            new ExtendedMenuType<>(RevivalAltarScreenHandler::new, BlockPos.STREAM_CODEC.cast())
    );

    public static void registerScreenHandlers() {
    }
}
