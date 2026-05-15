package org.gdduong.soulwake;

import net.fabricmc.api.ModInitializer;
import org.gdduong.soulwake.registry.ModBlocks;

public class Soulwake implements ModInitializer {

    public static final String MOD_ID = "soulwake";

    @Override
    public void onInitialize() {
        ModBlocks.registerModBlocks();
    }
}