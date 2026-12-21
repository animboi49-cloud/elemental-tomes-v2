package com.elementaltomes;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * A spell book. Right-click casts the selected move, Shift + right-click cycles to the next of the
 * three equipped moves. Which three moves are equipped is chosen at the Spell Altar.
 * Selection and cooldowns are kept in memory (they reset when the server restarts).
 */
public class TomeItem extends Item {
    private static final Map<String, Integer> SELECTED = new HashMap<>();
    private static final Map<String, Integer> READY_AT = new HashMap<>();

    private final Element element;

    public TomeItem(Properties properties, Element element) {
        super(properties);
        this.element = element;
    }

    public Element element() {
        return element;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }

        List<Spell> spells = Loadouts.equipped(sp.getUUID(), element);
        String selectKey = sp.getUUID() + ":" + element.id;
        int selected = SELECTED.getOrDefault(selectKey, 0) % spells.size();

        if (sp.isShiftKeyDown()) {
            selected = (selected + 1) % spells.size();
            SELECTED.put(selectKey, selected);
            message(sp, "Selected: " + spells.get(selected).name()
                    + "  (" + (selected + 1) + "/" + spells.size() + ")");
            return InteractionResult.SUCCESS;
        }

        Spell spell = spells.get(selected);
        int now = serverLevel.getServer().getTickCount();
        String cooldownKey = sp.getUUID() + ":" + spell.id();
        int readyAt = READY_AT.getOrDefault(cooldownKey, 0);
        if (now < readyAt) {
            double seconds = (readyAt - now) / 20.0;
            message(sp, spell.name() + " recharging... " + String.format(Locale.ROOT, "%.1f", seconds) + "s");
            return InteractionResult.SUCCESS;
        }

        READY_AT.put(cooldownKey, now + spell.cooldownTicks());
        spell.action().cast(serverLevel, sp);
        message(sp, spell.name() + "!");
        return InteractionResult.SUCCESS;
    }

    private void message(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text).withStyle(element.color), true);
    }
}
