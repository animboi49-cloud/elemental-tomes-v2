package com.elementaltomes;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static Block SPELL_ALTAR;
    public static Item SPELL_ALTAR_ITEM;

    private ModBlocks() {}

    public static void register() {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, ElementalTomes.id("spell_altar"));
        SPELL_ALTAR = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                new SpellAltarBlock(BlockBehaviour.Properties.of()
                        .strength(3.5f, 1200.0f)
                        .lightLevel(state -> 7)
                        .setId(blockKey)));

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, ElementalTomes.id("spell_altar"));
        SPELL_ALTAR_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(SPELL_ALTAR, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
    }
}
