package com.elementaltomes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/** One castable move: name, GUI description and icon, cooldown (ticks) and what it does. */
public record Spell(String id, String name, String description, Item icon, int cooldownTicks, Action action) {
    @FunctionalInterface
    public interface Action {
        void cast(ServerLevel level, ServerPlayer player);
    }
}
