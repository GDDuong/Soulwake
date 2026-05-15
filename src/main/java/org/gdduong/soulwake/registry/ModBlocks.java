package org.gdduong.soulwake.registry;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import org.gdduong.soulwake.Soulwake;
import org.gdduong.soulwake.blocks.RevivalAltarBlock;

import java.util.function.Function;

public class ModBlocks {

    public static final Block REVIVAL_ALTAR = register(
            "revival_altar",
            RevivalAltarBlock::new,
            AbstractBlock.Settings.copy(Blocks.OBSIDIAN),
            true
    );

    private static Block register(String name,
                                  Function<AbstractBlock.Settings, Block> factory,
                                  AbstractBlock.Settings settings,
                                  boolean registerItem) {

        Identifier id = Identifier.of(Soulwake.MOD_ID, name);

        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);

        Block block = factory.apply(settings.registryKey(blockKey));

        Registry.register(Registries.BLOCK, blockKey, block);

        if (registerItem) {
            RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);

            Item item = new BlockItem(block,
                    new Item.Settings()
                            .registryKey(itemKey)
                            .useBlockPrefixedTranslationKey()
            );

            Registry.register(Registries.ITEM, itemKey, item);
        }

        return block;
    }

    public static void registerModBlocks() {
        System.out.println("Registering blocks for Soulwake");
    }
}