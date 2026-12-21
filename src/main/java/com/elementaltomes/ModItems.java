package com.elementaltomes;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final Map<Element, Item> TOMES = new EnumMap<>(Element.class);

    private ModItems() {}

    public static void register() {
        for (Element element : Element.values()) {
            TOMES.put(element, registerItem(element.id + "_tome", props -> new TomeItem(props, element)));
        }
    }

    private static Item registerItem(String name, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ElementalTomes.id(name));
        // The id must be on the Properties before the Item is constructed (26.x rule).
        Item item = factory.apply(new Item.Properties().setId(key).stacksTo(1));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }
}
