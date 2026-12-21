package com.elementaltomes;

import java.util.List;
import net.minecraft.ChatFormatting;

public enum Element {
    FIRE("fire", "Fire", ChatFormatting.GOLD),
    WATER("water", "Water", ChatFormatting.AQUA),
    WIND("wind", "Wind", ChatFormatting.WHITE),
    LIGHTNING("lightning", "Lightning", ChatFormatting.YELLOW),
    VOID("void", "Void", ChatFormatting.DARK_PURPLE),
    EARTH("earth", "Earth", ChatFormatting.GREEN),
    ICE("ice", "Ice", ChatFormatting.BLUE);

    public final String id;
    public final String display;
    public final ChatFormatting color;

    Element(String id, String display, ChatFormatting color) {
        this.id = id;
        this.display = display;
        this.color = color;
    }

    public List<Spell> spells() {
        return Spells.forElement(this);
    }
}
