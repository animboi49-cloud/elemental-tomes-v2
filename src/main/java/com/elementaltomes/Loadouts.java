package com.elementaltomes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Which 3 moves each player has equipped on each tome. Saved to config/elemental_tomes_loadouts.json,
 * so it survives restarts. Each tome has a pool of moves; a loadout is 3 indices into that pool.
 */
final class Loadouts {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type TYPE = new TypeToken<Map<String, Map<String, List<Integer>>>>() {}.getType();
    private static Map<String, Map<String, List<Integer>>> data;

    private Loadouts() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("elemental_tomes_loadouts.json");
    }

    private static Map<String, Map<String, List<Integer>>> data() {
        if (data == null) {
            data = new HashMap<>();
            Path f = file();
            if (Files.exists(f)) {
                try {
                    Map<String, Map<String, List<Integer>>> loaded = GSON.fromJson(Files.readString(f), TYPE);
                    if (loaded != null) {
                        data = loaded;
                    }
                } catch (Exception e) {
                    ElementalTomes.LOGGER.warn("Could not read loadouts file, starting fresh", e);
                }
            }
        }
        return data;
    }

    private static void save() {
        try {
            Files.writeString(file(), GSON.toJson(data()));
        } catch (IOException e) {
            ElementalTomes.LOGGER.warn("Could not save loadouts file", e);
        }
    }

    /** Pool indices equipped in the 3 move slots (defaults to the first three moves). */
    static int[] slots(UUID player, Element element) {
        int[] out = {0, 1, 2};
        Map<String, List<Integer>> mine = data().get(player.toString());
        List<Integer> saved = mine == null ? null : mine.get(element.id);
        int poolSize = element.spells().size();
        if (saved != null && saved.size() == 3) {
            Set<Integer> seen = new HashSet<>();
            boolean ok = true;
            for (int v : saved) {
                if (v < 0 || v >= poolSize || !seen.add(v)) {
                    ok = false;
                }
            }
            if (ok) {
                for (int i = 0; i < 3; i++) {
                    out[i] = saved.get(i);
                }
            }
        }
        return out;
    }

    static List<Spell> equipped(UUID player, Element element) {
        int[] idx = slots(player, element);
        List<Spell> pool = element.spells();
        return List.of(pool.get(idx[0]), pool.get(idx[1]), pool.get(idx[2]));
    }

    /** Puts pool move poolIndex into move slot slot; if it was already in another slot, the two swap. */
    static void equip(UUID player, Element element, int slot, int poolIndex) {
        int[] arr = slots(player, element);
        for (int t = 0; t < 3; t++) {
            if (t != slot && arr[t] == poolIndex) {
                arr[t] = arr[slot];
            }
        }
        arr[slot] = poolIndex;
        List<Integer> saved = new ArrayList<>();
        for (int v : arr) {
            saved.add(v);
        }
        data().computeIfAbsent(player.toString(), k -> new HashMap<>()).put(element.id, saved);
        save();
    }
}
