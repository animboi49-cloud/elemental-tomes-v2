package com.elementaltomes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/**
 * The Spell Altar screen. It reuses the vanilla 6-row chest screen, so no client code is needed:
 * every slot is a button and clicks are handled here on the server.
 *
 *   top row   : pick which tome to edit
 *   middle    : the three equipped moves (click one to choose which to replace)
 *   bottom    : every move that tome knows (click one to equip it)
 */
public class AltarMenu extends ChestMenu {
    private static final int[] EQUIP_SLOTS = {20, 22, 24};
    private static final int POOL_START = 38;

    private final SimpleContainer box;
    private final ServerPlayer owner;
    private Element viewing = Element.FIRE;
    private int editing = 0;

    private AltarMenu(int id, Inventory inventory, SimpleContainer box, ServerPlayer owner) {
        super(MenuType.GENERIC_9x6, id, inventory, box, 6);
        this.box = box;
        this.owner = owner;
        if (owner.getMainHandItem().getItem() instanceof TomeItem tome) {
            this.viewing = tome.element();
        }
        refresh();
    }

    public static AltarMenu create(int id, Inventory inventory, ServerPlayer owner) {
        return new AltarMenu(id, inventory, new SimpleContainer(54), owner);
    }

    // ------------------------------------------------------------------ drawing

    private static ItemStack named(ItemStack stack, String name, ChatFormatting color) {
        stack.set(DataComponents.CUSTOM_NAME,
                Component.literal(name).withStyle(Style.EMPTY.withItalic(false).withColor(color)));
        return stack;
    }

    private static ItemStack lore(ItemStack stack, String... lines) {
        List<Component> out = new ArrayList<>();
        for (String line : lines) {
            out.add(Component.literal(line).withStyle(Style.EMPTY.withItalic(false).withColor(ChatFormatting.GRAY)));
        }
        stack.set(DataComponents.LORE, new ItemLore(out));
        return stack;
    }

    private static String cooldown(Spell spell) {
        return "Cooldown: " + String.format(Locale.ROOT, "%.1f", spell.cooldownTicks() / 20.0) + "s";
    }

    private void refresh() {
        for (int i = 0; i < 54; i++) {
            box.setItem(i, named(new ItemStack(Items.GRAY_STAINED_GLASS_PANE), " ", ChatFormatting.DARK_GRAY));
        }

        Element[] all = Element.values();
        for (int i = 0; i < all.length; i++) {
            boolean sel = all[i] == viewing;
            ItemStack tome = new ItemStack(ModItems.TOMES.get(all[i]));
            named(tome, sel ? "» " + all[i].display + " «" : all[i].display, all[i].color);
            lore(tome, sel ? "Editing this tome" : "Click to edit this tome");
            box.setItem(1 + i, tome);
        }

        List<Spell> pool = viewing.spells();
        int[] equipped = Loadouts.slots(owner.getUUID(), viewing);

        for (int s = 0; s < 3; s++) {
            Spell spell = pool.get(equipped[s]);
            boolean sel = s == editing;
            ItemStack icon = new ItemStack(spell.icon());
            named(icon, (sel ? "▶ " : "") + "Move " + (s + 1) + ": " + spell.name(),
                    sel ? ChatFormatting.YELLOW : viewing.color);
            lore(icon, spell.description(), cooldown(spell),
                    sel ? "Now pick a move below to replace this one" : "Click to choose this slot");
            box.setItem(EQUIP_SLOTS[s], icon);
        }

        for (int i = 0; i < pool.size(); i++) {
            Spell spell = pool.get(i);
            int at = -1;
            for (int s = 0; s < 3; s++) {
                if (equipped[s] == i) {
                    at = s;
                }
            }
            ItemStack icon = new ItemStack(spell.icon());
            named(icon, spell.name(), at >= 0 ? ChatFormatting.GREEN : ChatFormatting.WHITE);
            lore(icon, spell.description(), cooldown(spell),
                    at >= 0 ? "Equipped as move " + (at + 1) : "Click to equip as move " + (editing + 1));
            box.setItem(POOL_START + i, icon);
        }

        ItemStack help = named(new ItemStack(Items.BOOK), "Spell Altar", ChatFormatting.LIGHT_PURPLE);
        lore(help, "1. Pick a tome at the top", "2. Pick which of its 3 moves to change",
                "3. Click a move at the bottom to equip it", "Shift + right-click a tome to cycle moves");
        box.setItem(49, help);
    }

    // ----------------------------------------------------------------- clicking

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        Element[] all = Element.values();
        if (slotId >= 1 && slotId <= all.length) {
            viewing = all[slotId - 1];
            editing = 0;
            refresh();
        } else if (slotId == EQUIP_SLOTS[0] || slotId == EQUIP_SLOTS[1] || slotId == EQUIP_SLOTS[2]) {
            editing = (slotId - EQUIP_SLOTS[0]) / 2;
            refresh();
        } else if (slotId >= POOL_START && slotId < POOL_START + viewing.spells().size()) {
            Loadouts.equip(owner.getUUID(), viewing, editing, slotId - POOL_START);
            refresh();
        }
        // Nothing in this menu can be picked up, so undo anything the client predicted.
        setCarried(ItemStack.EMPTY);
        sendAllDataToRemote();
    }
}
