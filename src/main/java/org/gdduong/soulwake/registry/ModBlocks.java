package org.gdduong.soulwake.registry;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.gdduong.soulwake.Soulwake;
import org.gdduong.soulwake.blocks.RevivalAltarBlock;
import org.gdduong.soulwake.blocks.RevivalAltarBlockEntity;

import java.util.function.Function;

public class ModBlocks {

    public static final Block REVIVAL_ALTAR = register(
            "revival_altar",
            RevivalAltarBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN),
            true
    );

    public static final BlockEntityType<RevivalAltarBlockEntity> REVIVAL_ALTAR_BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(Soulwake.MOD_ID, "revival_altar"),
            FabricBlockEntityTypeBuilder.create(RevivalAltarBlockEntity::new, REVIVAL_ALTAR).build()
    );

    private static Block register(String name,
                                  Function<BlockBehaviour.Properties, Block> factory,
                                  BlockBehaviour.Properties settings,
                                  boolean registerItem) {

        Identifier id = Identifier.fromNamespaceAndPath(Soulwake.MOD_ID, name);

        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);

        Block block = factory.apply(settings.setId(blockKey));

        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        if (registerItem) {
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

            Item item = new BlockItem(block,
                    new Item.Properties()
                            .setId(itemKey)
                            .useBlockDescriptionPrefix()
            );

            Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        }

        return block;
    }

    public static void registerModBlocks() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> output.accept(REVIVAL_ALTAR));
    }
}
