package com.elementaltomes;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 35 spells: a pool of five per element. The first three are the defaults; the altar lets you swap.
 * Cooldowns are in ticks (20 ticks = 1 second).
 */
final class Spells {
    private static final Map<Element, List<Spell>> BY_ELEMENT = new EnumMap<>(Element.class);

    static List<Spell> forElement(Element e) {
        return BY_ELEMENT.get(e);
    }

    private static Spell s(String id, String name, Item icon, int cd, String desc, Spell.Action action) {
        return new Spell(id, name, desc, icon, cd, action);
    }

    static {
        BY_ELEMENT.put(Element.FIRE, List.of(
                s("fire_burst", "Fire Burst", Items.FIRE_CHARGE, 60, "Three waves of flame ripple out and ignite everything.", Spells::fireBurst),
                s("flame_lance", "Flame Lance", Items.BLAZE_ROD, 80, "A piercing beam that detonates in blue flame at its end.", Spells::flameLance),
                s("inferno", "Inferno", Items.MAGMA_BLOCK, 240, "Marks the ground, then a pillar of blue fire erupts there.", Spells::inferno),
                s("phoenix_rising", "Phoenix Rising", Items.FEATHER, 200, "Blast upward in a burst of fire, fireproof while you glide.", Spells::phoenixRising),
                s("flame_wall", "Flame Wall", Items.BLAZE_POWDER, 160, "A wall of fire that burns anything that touches it.", Spells::flameWall)));
        BY_ELEMENT.put(Element.WATER, List.of(
                s("water_jet", "Water Jet", Items.WATER_BUCKET, 40, "A high-pressure jet that shoves enemies back.", Spells::waterJet),
                s("tidal_wave", "Tidal Wave", Items.PRISMARINE_SHARD, 120, "A wall of water rushes forward, carrying everything with it.", Spells::tidalWave),
                s("healing_rain", "Healing Rain", Items.HEART_OF_THE_SEA, 400, "A rain cloud that heals you and nearby players for six seconds.", Spells::healingRain),
                s("bubble_prison", "Bubble Prison", Items.PRISMARINE_CRYSTALS, 180, "Traps an enemy in a floating bubble, then lets them fall.", Spells::bubblePrison),
                s("geyser", "Geyser", Items.TUBE_CORAL, 140, "Marks a spot; a geyser erupts and launches anyone above it.", Spells::geyser)));
        BY_ELEMENT.put(Element.WIND, List.of(
                s("gust", "Gust", Items.FEATHER, 50, "A cone of wind that blasts enemies away.", Spells::gust),
                s("air_dash", "Air Dash", Items.PHANTOM_MEMBRANE, 60, "Dash forward and knock aside whatever is in your path.", Spells::airDash),
                s("cyclone", "Cyclone", Items.WIND_CHARGE, 200, "A vortex drags enemies in and lifts them, then hurls them out.", Spells::cyclone),
                s("updraft", "Updraft", Items.FIREWORK_ROCKET, 300, "Rocket skyward, then drift down gently.", Spells::updraft),
                s("razor_wind", "Razor Wind", Items.SHEARS, 80, "Three cutting crescents of wind fan out in front of you.", Spells::razorWind)));
        BY_ELEMENT.put(Element.LIGHTNING, List.of(
                s("spark", "Spark", Items.LIGHTNING_ROD, 50, "Fires a spark; lightning strikes wherever it lands.", Spells::spark),
                s("chain_lightning", "Chain Lightning", Items.COPPER_INGOT, 120, "Lightning leaps from enemy to enemy, up to six targets.", Spells::chainLightning),
                s("thunder_strike", "Thunder Strike", Items.TRIDENT, 300, "Three bolts crash down in a triangle around the target.", Spells::thunderStrike),
                s("static_field", "Static Field", Items.AMETHYST_SHARD, 240, "A crackling aura that zaps everything nearby and speeds you up.", Spells::staticField),
                s("overcharge", "Overcharge", Items.GLOWSTONE_DUST, 400, "Supercharge yourself with speed, strength and haste.", Spells::overcharge)));
        BY_ELEMENT.put(Element.VOID, List.of(
                s("void_pull", "Void Pull", Items.ENDER_PEARL, 120, "Opens a singularity that drags enemies in, then implodes.", Spells::voidPull),
                s("shadow_step", "Shadow Step", Items.ENDER_EYE, 80, "Blink forward through the shadows.", Spells::shadowStep),
                s("void_rift", "Void Rift", Items.CRYING_OBSIDIAN, 300, "A rift that gnaws at enemies, slowing and blinding them.", Spells::voidRift),
                s("phase_shift", "Phase Shift", Items.DRAGON_BREATH, 300, "Fade from sight and move faster for eight seconds.", Spells::phaseShift),
                s("dimensional_swap", "Dimensional Swap", Items.ECHO_SHARD, 160, "Trade places with the creature you are looking at.", Spells::dimensionalSwap)));
        BY_ELEMENT.put(Element.EARTH, List.of(
                s("stone_spike", "Stone Spike", Items.POINTED_DRIPSTONE, 60, "Raises the ground under a target into a pillar, lifting them skyward.", Spells::stoneSpike),
                s("earthen_armor", "Earthen Armor", Items.SHIELD, 400, "Stone plating: resistance and absorption for twenty seconds.", Spells::earthenArmor),
                s("quake", "Quake", Items.GRAVEL, 200, "Shockwaves roll out and throw grounded enemies into the air.", Spells::quake),
                s("rockfall", "Rockfall", Items.FLINT, 220, "Boulders rain from the sky around the target point.", Spells::rockfall),
                s("earth_wall", "Earth Wall", Items.STONE_BRICKS, 240, "Raises a wall of earth in front of you.", Spells::earthWall)));
        BY_ELEMENT.put(Element.ICE, List.of(
                s("frost_bolt", "Frost Bolt", Items.SNOWBALL, 40, "A freezing bolt that shatters into frost on impact.", Spells::frostBolt),
                s("frost_nova", "Frost Nova", Items.BLUE_ICE, 160, "Freezes everything around you, then shatters them.", Spells::frostNova),
                s("ice_bridge", "Ice Bridge", Items.PACKED_ICE, 100, "Lays an ice bridge ahead of you that melts away after a while.", Spells::iceBridge),
                s("glacial_spikes", "Glacial Spikes", Items.QUARTZ, 160, "A line of ice spikes erupts forward and impales enemies.", Spells::glacialSpikes),
                s("blizzard", "Blizzard", Items.POWDER_SNOW_BUCKET, 300, "A storm of ice that chills and cuts everything inside it.", Spells::blizzard)));
    }

    private Spells() {}

    // ================================================================== FIRE

    private static void fireBurst(ServerLevel l, ServerPlayer p) {
        Vec3 c = p.position().add(0, 1, 0);
        Set<LivingEntity> hit = new HashSet<>();
        Fx.sound(l, "minecraft:entity.blaze.shoot", c, 1f, 0.7f);
        for (int w = 0; w < 3; w++) {
            double r = 2.5 + w * 2.5;
            Fx.later(w * 5, () -> {
                Fx.ring(l, ModParticles.FIRE, c, r, (int) (r * 10));
                for (LivingEntity e : Fx.near(l, p, c, r)) {
                    if (hit.add(e)) {
                        Fx.hurt(l, p, e, 5f);
                        e.igniteForSeconds(4);
                        Fx.push(e, e.position().subtract(p.position()).normalize().scale(0.7).add(0, 0.25, 0));
                    }
                }
            });
        }
    }

    private static void flameLance(ServerLevel l, ServerPlayer p) {
        Fx.beam(l, p, 20, ModParticles.FIRE, e -> {
            Fx.hurt(l, p, e, 6f);
            e.igniteForSeconds(6);
        });
        Vec3 end = Fx.target(l, p, 20);
        Fx.sound(l, "minecraft:entity.blaze.shoot", p.position(), 1f, 1.2f);
        Fx.later(4, () -> {
            Fx.particles(l, ModParticles.BLUE_FLAME, end, 45, 1.0, 0.05);
            Fx.ring(l, ModParticles.BLUE_FLAME, end, 2.5, 24);
            Fx.sound(l, "minecraft:entity.generic.explode", end, 0.7f, 1.4f);
            for (LivingEntity e : Fx.near(l, p, end, 2.5)) {
                Fx.hurt(l, p, e, 4f);
                e.igniteForSeconds(8);
            }
        });
    }

    private static void inferno(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 24);
        Fx.ring(l, ModParticles.BLUE_FLAME, t.add(0, 0.1, 0), 3.5, 40);
        Fx.sound(l, "minecraft:block.fire.ambient", t, 1f, 0.6f);
        Fx.later(10, () -> Fx.sound(l, "minecraft:entity.generic.explode", t, 0.8f, 0.6f));
        for (int i = 0; i < 12; i++) {
            int k = i;
            Fx.later(10 + k * 3, () -> {
                Fx.particles(l, ModParticles.BLUE_FLAME, t.add(0, k * 0.4, 0), 24, 1.1, 0.03);
                if (k % 3 == 0) {
                    for (LivingEntity e : Fx.near(l, p, t.add(0, 1.5, 0), 3.5)) {
                        Fx.hurt(l, p, e, 3f);
                        e.igniteForSeconds(6);
                        Fx.push(e, new Vec3(0, 0.35, 0));
                    }
                }
            });
        }
    }

    private static void phoenixRising(ServerLevel l, ServerPlayer p) {
        Vec3 h = Fx.flatLook(p);
        Fx.effect(l, p, "fire_resistance", 8, 0);
        Fx.effect(l, p, "slow_falling", 6, 0);
        for (LivingEntity e : Fx.near(l, p, p.position().add(0, 1, 0), 4)) {
            Fx.hurt(l, p, e, 5f);
            e.igniteForSeconds(5);
            Fx.push(e, e.position().subtract(p.position()).normalize().scale(0.6).add(0, 0.3, 0));
        }
        p.setDeltaMovement(h.x * 0.6, 1.5, h.z * 0.6);
        p.hurtMarked = true;
        p.resetFallDistance();
        Fx.sound(l, "minecraft:entity.blaze.shoot", p.position(), 1f, 0.5f);
        Fx.repeat(2, 14, i -> {
            if (Fx.valid(p)) {
                Fx.particles(l, ModParticles.FIRE, p.position().add(0, 0.6, 0), 18, 0.5, 0.04);
            }
        });
    }

    private static void flameWall(ServerLevel l, ServerPlayer p) {
        Vec3 h = Fx.flatLook(p);
        Vec3 side = new Vec3(-h.z, 0, h.x);
        Vec3 c = p.position().add(h.scale(3.5)).add(0, 0.2, 0);
        Fx.sound(l, "minecraft:block.fire.ambient", c, 1f, 0.8f);
        Fx.repeat(5, 16, i -> {
            for (int w = -3; w <= 3; w++) {
                Vec3 base = c.add(side.scale(w));
                Fx.particles(l, ModParticles.FIRE, base.add(0, 0.4, 0), 4, 0.2, 0.03);
                Fx.particles(l, ModParticles.FIRE, base.add(0, 1.2, 0), 3, 0.2, 0.03);
            }
            for (LivingEntity e : Fx.near(l, p, c.add(0, 1, 0), 4)) {
                Vec3 off = e.position().subtract(c);
                if (Math.abs(off.dot(side)) <= 3.5 && Math.abs(off.dot(h)) <= 1.5) {
                    Fx.hurt(l, p, e, 2.5f);
                    e.igniteForSeconds(4);
                }
            }
        });
    }

    // ================================================================= WATER

    private static void waterJet(ServerLevel l, ServerPlayer p) {
        Vec3 dir = p.getLookAngle();
        Fx.beam(l, p, 16, ModParticles.WATER, e -> {
            Fx.hurt(l, p, e, 4f);
            Fx.push(e, dir.scale(1.1).add(0, 0.2, 0));
        });
        Fx.sound(l, "minecraft:entity.generic.splash", p.position(), 0.8f, 1.3f);
    }

    private static void tidalWave(ServerLevel l, ServerPlayer p) {
        Vec3 h = Fx.flatLook(p);
        Vec3 side = new Vec3(-h.z, 0, h.x);
        Vec3 start = p.position().add(h.scale(1.5)).add(0, 0.4, 0);
        Set<LivingEntity> hit = new HashSet<>();
        Fx.sound(l, "minecraft:entity.generic.splash", start, 1.2f, 0.6f);
        p.clearFire();
        for (int i = 0; i < 14; i++) {
            int k = i;
            Fx.later(k * 2, () -> {
                Vec3 c = start.add(h.scale(k));
                for (int w = -3; w <= 3; w++) {
                    Fx.particles(l, ModParticles.WATER, c.add(side.scale(w)).add(0, 0.3 + (k % 3) * 0.3, 0), 3, 0.25, 0.02);
                }
                for (LivingEntity e : Fx.near(l, p, c.add(0, 0.8, 0), 3.3)) {
                    Fx.push(e, h.scale(0.6).add(0, 0.15, 0));
                    if (hit.add(e)) {
                        Fx.hurt(l, p, e, 4f);
                    }
                }
            });
        }
    }

    private static void healingRain(ServerLevel l, ServerPlayer p) {
        Vec3 c = p.position();
        Fx.sound(l, "minecraft:weather.rain", c, 1f, 1f);
        Fx.repeat(10, 12, i -> {
            Fx.particles(l, ModParticles.WATER, c.add(0, 3, 0), 40, 3.0, 0.0);
            for (ServerPlayer other : l.players()) {
                if (other.position().distanceToSqr(c) <= 36) {
                    other.heal(1.5f);
                    other.clearFire();
                }
            }
        });
    }

    private static void bubblePrison(ServerLevel l, ServerPlayer p) {
        LivingEntity t = Fx.aimed(l, p, 16);
        if (t == null) {
            Fx.msg(p, "No target in sight");
            return;
        }
        Fx.effect(l, t, "levitation", 3, 1);
        Fx.effect(l, t, "slowness", 4, 3);
        Fx.sound(l, "minecraft:entity.generic.splash", Fx.center(t), 1f, 1.5f);
        Fx.repeat(5, 12, i -> {
            if (!t.isAlive()) {
                return;
            }
            Vec3 c = Fx.center(t);
            for (int a = 0; a < 12; a++) {
                double ang = a * Math.PI / 6;
                Fx.particles(l, ModParticles.WATER, c.add(Math.cos(ang) * 1.1, (i % 4 - 1.5) * 0.4, Math.sin(ang) * 1.1), 1, 0.02, 0.0);
            }
            if (i % 2 == 0) {
                Fx.hurt(l, p, t, 2f);
            }
        });
    }

    private static void geyser(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 20);
        Fx.ring(l, ModParticles.WATER, t.add(0, 0.1, 0), 2.5, 30);
        Fx.sound(l, "minecraft:entity.generic.splash", t, 0.8f, 1.0f);
        Fx.later(12, () -> {
            Fx.sound(l, "minecraft:entity.generic.splash", t, 1.3f, 0.5f);
            for (int i = 0; i < 8; i++) {
                int k = i;
                Fx.later(k, () -> Fx.particles(l, ModParticles.WATER, t.add(0, k * 0.8, 0), 20, 0.5, 0.05));
            }
            for (LivingEntity e : Fx.near(l, p, t.add(0, 1, 0), 2.6)) {
                Fx.hurt(l, p, e, 5f);
                Fx.push(e, new Vec3(0, 1.6, 0));
            }
        });
    }

    // ================================================================== WIND

    private static void gust(ServerLevel l, ServerPlayer p) {
        Vec3 dir = p.getLookAngle();
        Vec3 eye = p.getEyePosition();
        for (LivingEntity e : Fx.near(l, p, eye.add(dir.scale(4)), 6)) {
            Vec3 to = Fx.center(e).subtract(eye);
            if (to.lengthSqr() > 0.01 && to.normalize().dot(dir) > 0.5) {
                Fx.hurt(l, p, e, 2f);
                Fx.push(e, dir.scale(2.2).add(0, 0.3, 0));
            }
        }
        for (int i = 1; i <= 8; i++) {
            Fx.particles(l, ModParticles.WIND, eye.add(dir.scale(i)), 3, 0.3 + i * 0.05, 0.02);
        }
        Fx.sound(l, "minecraft:entity.ender_dragon.flap", p.position(), 0.8f, 1.4f);
    }

    private static void airDash(ServerLevel l, ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        Set<LivingEntity> hit = new HashSet<>();
        p.setDeltaMovement(look.scale(1.9).add(0, 0.2, 0));
        p.hurtMarked = true;
        p.resetFallDistance();
        Fx.sound(l, "minecraft:entity.ender_dragon.flap", p.position(), 1f, 1.6f);
        Fx.repeat(1, 10, i -> {
            if (!Fx.valid(p)) {
                return;
            }
            Fx.particles(l, ModParticles.WIND, p.position().add(0, 0.9, 0), 6, 0.35, 0.02);
            for (LivingEntity e : Fx.near(l, p, p.position().add(0, 1, 0), 1.8)) {
                if (hit.add(e)) {
                    Fx.hurt(l, p, e, 4f);
                    Fx.push(e, look.scale(0.9).add(0, 0.3, 0));
                }
            }
        });
    }

    private static void cyclone(ServerLevel l, ServerPlayer p) {
        Vec3 c = p.position();
        Fx.sound(l, "minecraft:entity.ender_dragon.flap", c, 1.2f, 0.6f);
        Fx.repeat(2, 30, i -> {
            for (int a = 0; a < 3; a++) {
                double ang = i * 0.6 + a * 2.094;
                for (int hgt = 0; hgt < 5; hgt++) {
                    double r = 0.8 + hgt * 0.5;
                    Fx.particles(l, ModParticles.WIND,
                            c.add(Math.cos(ang + hgt * 0.4) * r, 0.3 + hgt * 0.8, Math.sin(ang + hgt * 0.4) * r), 1, 0.02, 0.0);
                }
            }
            for (LivingEntity e : Fx.near(l, p, c.add(0, 2, 0), 5)) {
                Vec3 flat = new Vec3(c.x - e.getX(), 0, c.z - e.getZ());
                Vec3 pull = flat.lengthSqr() > 0.01 ? flat.normalize().scale(0.18) : Vec3.ZERO;
                Fx.push(e, pull.add(0, 0.1, 0));
            }
        });
        Fx.later(62, () -> {
            Fx.ring(l, ModParticles.WIND, c.add(0, 1, 0), 5, 50);
            for (LivingEntity e : Fx.near(l, p, c.add(0, 2, 0), 5)) {
                Fx.hurt(l, p, e, 5f);
                Fx.push(e, e.position().subtract(c).normalize().scale(1.2).add(0, 0.4, 0));
            }
        });
    }

    private static void updraft(ServerLevel l, ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        p.setDeltaMovement(look.x * 0.3, 1.8, look.z * 0.3);
        p.hurtMarked = true;
        p.resetFallDistance();
        Fx.effect(l, p, "slow_falling", 12, 0);
        Fx.ring(l, ModParticles.WIND, p.position().add(0, 0.3, 0), 1.5, 24);
        Fx.sound(l, "minecraft:entity.firework_rocket.launch", p.position(), 1f, 1f);
        Fx.repeat(2, 10, i -> {
            if (Fx.valid(p)) {
                Fx.particles(l, ModParticles.WIND, p.position().add(0, 0.3, 0), 14, 0.4, 0.03);
            }
        });
    }

    private static void razorWind(ServerLevel l, ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        for (int i = -1; i <= 1; i++) {
            Vec3 dir = look.yRot((float) (i * 0.35));
            Fx.beamDir(l, p, dir, 14, ModParticles.WIND, e -> {
                Fx.hurt(l, p, e, 4f);
                Fx.push(e, dir.scale(0.6).add(0, 0.2, 0));
            });
        }
        Fx.sound(l, "minecraft:entity.player.attack.sweep", p.position(), 1f, 1.4f);
    }

    // =============================================================== LIGHTNING

    private static void spark(ServerLevel l, ServerPlayer p) {
        Vec3 start = p.getEyePosition().add(0, -0.2, 0);
        LivingEntity tgt = Fx.aimed(l, p, 26);
        Vec3 end = tgt != null ? tgt.position() : Fx.target(l, p, 26);
        Vec3 delta = end.subtract(start);
        Fx.sound(l, "minecraft:entity.lightning_bolt.impact", p.position(), 0.4f, 2f);
        for (int i = 0; i <= 5; i++) {
            int k = i;
            Fx.later(k, () -> Fx.particles(l, ModParticles.LIGHTNING, start.add(delta.scale(k / 5.0)), 5, 0.12, 0.02));
        }
        Fx.later(6, () -> {
            Fx.cmd(l, "summon minecraft:lightning_bolt " + Fx.f(end.x) + " " + Fx.f(end.y) + " " + Fx.f(end.z));
            Fx.particles(l, ModParticles.LIGHTNING, end.add(0, 0.5, 0), 40, 1.0, 0.1);
            for (LivingEntity e : Fx.near(l, p, end.add(0, 1, 0), 2.5)) {
                Fx.hurt(l, p, e, 4f);
            }
        });
    }

    private static void chainLightning(ServerLevel l, ServerPlayer p) {
        Vec3 from = p.getEyePosition().add(0, -0.2, 0);
        LivingEntity first = Fx.aimed(l, p, 18);
        Fx.sound(l, "minecraft:entity.lightning_bolt.impact", p.position(), 0.6f, 1.6f);
        if (first == null) {
            Fx.arc(l, ModParticles.LIGHTNING, from, from.add(p.getLookAngle().scale(8)));
            return;
        }

        List<LivingEntity> chain = new ArrayList<>();
        Set<LivingEntity> seen = new HashSet<>();
        LivingEntity current = first;
        while (current != null && chain.size() < 6) {
            chain.add(current);
            seen.add(current);
            LivingEntity next = null;
            double nearest = 49;
            for (LivingEntity e : Fx.near(l, p, Fx.center(current), 7)) {
                if (seen.contains(e)) {
                    continue;
                }
                double d = e.position().distanceToSqr(current.position());
                if (d < nearest) {
                    nearest = d;
                    next = e;
                }
            }
            current = next;
        }

        for (int i = 0; i < chain.size(); i++) {
            int k = i;
            Vec3 a = i == 0 ? from : Fx.center(chain.get(i - 1));
            Fx.later(k * 3, () -> {
                LivingEntity e = chain.get(k);
                Fx.arc(l, ModParticles.LIGHTNING, a, Fx.center(e));
                Fx.hurt(l, p, e, 6f);
                Fx.sound(l, "minecraft:entity.lightning_bolt.impact", e.position(), 0.5f, 1.8f);
            });
        }
    }

    private static void thunderStrike(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 30);
        Fx.ring(l, ModParticles.LIGHTNING, t.add(0, 0.1, 0), 4, 40);
        for (int i = 0; i < 3; i++) {
            double ang = i * 2.094;
            Vec3 pos = i == 0 ? t : t.add(Math.cos(ang) * 3.5, 0, Math.sin(ang) * 3.5);
            Fx.later(10 + i * 8, () -> {
                Fx.cmd(l, "summon minecraft:lightning_bolt " + Fx.f(pos.x) + " " + Fx.f(pos.y) + " " + Fx.f(pos.z));
                Fx.particles(l, ModParticles.LIGHTNING, pos.add(0, 1, 0), 50, 1.0, 0.1);
                for (LivingEntity e : Fx.near(l, p, pos.add(0, 1, 0), 3)) {
                    Fx.hurt(l, p, e, 6f);
                }
            });
        }
    }

    private static void staticField(ServerLevel l, ServerPlayer p) {
        Fx.effect(l, p, "speed", 6, 1);
        Fx.sound(l, "minecraft:block.beacon.activate", p.position(), 1f, 2f);
        Fx.repeat(6, 16, i -> {
            if (!Fx.valid(p)) {
                return;
            }
            Vec3 c = p.position().add(0, 1, 0);
            Fx.ring(l, ModParticles.LIGHTNING, c.add(0, -0.6, 0), 4.5, 24);
            for (LivingEntity e : Fx.near(l, p, c, 5)) {
                Fx.arc(l, ModParticles.LIGHTNING, c, Fx.center(e));
                Fx.hurt(l, p, e, 2.5f);
            }
        });
    }

    private static void overcharge(ServerLevel l, ServerPlayer p) {
        Fx.effect(l, p, "speed", 10, 2);
        Fx.effect(l, p, "strength", 10, 1);
        Fx.effect(l, p, "haste", 10, 1);
        Vec3 pos = p.position();
        Fx.particles(l, ModParticles.LIGHTNING, pos.add(0, 1, 0), 60, 0.7, 0.1);
        Fx.arc(l, ModParticles.LIGHTNING, pos, pos.add(0, 6, 0));
        Fx.ring(l, ModParticles.LIGHTNING, pos.add(0, 0.2, 0), 2, 30);
        Fx.sound(l, "minecraft:entity.lightning_bolt.thunder", pos, 0.5f, 1.5f);
    }

    // ================================================================== VOID

    private static void voidPull(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 16).add(0, 1, 0);
        Fx.sound(l, "minecraft:entity.enderman.teleport", t, 1f, 0.5f);
        Fx.repeat(2, 20, i -> {
            Fx.particles(l, ModParticles.VOID, t, 10, 0.5, 0.01);
            Fx.ring(l, ModParticles.VOID, t, 3.0 - i * 0.12, 16);
            for (LivingEntity e : Fx.near(l, p, t, 9)) {
                Fx.push(e, t.subtract(Fx.center(e)).normalize().scale(0.22));
            }
        });
        Fx.later(42, () -> {
            Fx.particles(l, ModParticles.VOID, t, 80, 1.5, 0.15);
            Fx.sound(l, "minecraft:entity.generic.explode", t, 0.8f, 0.5f);
            for (LivingEntity e : Fx.near(l, p, t, 3.5)) {
                Fx.hurt(l, p, e, 5f);
            }
        });
    }

    private static void shadowStep(ServerLevel l, ServerPlayer p) {
        Vec3 from = p.position();
        Vec3 dest = Fx.target(l, p, 14).subtract(p.getLookAngle().scale(0.6));
        Fx.arc(l, ModParticles.VOID, from.add(0, 1, 0), dest.add(0, 1, 0));
        Fx.particles(l, ModParticles.VOID, from.add(0, 1, 0), 40, 0.5, 0.05);
        Fx.tpTo(l, p, dest);
        p.resetFallDistance();
        Fx.particles(l, ModParticles.VOID, dest.add(0, 1, 0), 40, 0.5, 0.05);
        Fx.sound(l, "minecraft:entity.enderman.teleport", dest, 1f, 1.2f);
    }

    private static void voidRift(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 20).add(0, 0.2, 0);
        Fx.sound(l, "minecraft:entity.warden.sonic_boom", t, 0.6f, 1f);
        Fx.repeat(5, 16, i -> {
            Fx.ring(l, ModParticles.VOID, t, 1 + (i % 6) * 0.8, 30);
            Fx.particles(l, ModParticles.VOID, t.add(0, 1, 0), 20, 1.2, 0.03);
            if (i % 2 == 0) {
                for (LivingEntity e : Fx.near(l, p, t.add(0, 1, 0), 5)) {
                    Fx.hurt(l, p, e, 2.5f);
                    Fx.effect(l, e, "slowness", 2, 2);
                    Fx.effect(l, e, "darkness", 3, 0);
                }
            }
        });
    }

    private static void phaseShift(ServerLevel l, ServerPlayer p) {
        Fx.effect(l, p, "invisibility", 8, 0);
        Fx.effect(l, p, "speed", 8, 1);
        Fx.particles(l, ModParticles.VOID, p.position().add(0, 1, 0), 60, 0.7, 0.05);
        Fx.sound(l, "minecraft:entity.enderman.teleport", p.position(), 1f, 0.6f);
    }

    private static void dimensionalSwap(ServerLevel l, ServerPlayer p) {
        LivingEntity t = Fx.aimed(l, p, 20);
        if (t == null) {
            Fx.msg(p, "No target in sight");
            return;
        }
        Vec3 a = p.position();
        Vec3 b = t.position();
        Fx.arc(l, ModParticles.VOID, a.add(0, 1, 0), b.add(0, 1, 0));
        Fx.tpTo(l, p, b);
        Fx.tpTo(l, t, a);
        Fx.particles(l, ModParticles.VOID, a.add(0, 1, 0), 40, 0.5, 0.05);
        Fx.particles(l, ModParticles.VOID, b.add(0, 1, 0), 40, 0.5, 0.05);
        Fx.effect(l, t, "slowness", 3, 1);
        Fx.sound(l, "minecraft:entity.enderman.teleport", b, 1f, 0.8f);
    }

    // ================================================================= EARTH

    private static void stoneSpike(ServerLevel l, ServerPlayer p) {
        LivingEntity tgt = Fx.aimed(l, p, 14);
        Vec3 at = tgt != null ? tgt.position() : Fx.target(l, p, 14);
        BlockPos c = BlockPos.containing(at.x, at.y, at.z);
        List<BlockPos> bases = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos g = Terrain.groundTop(l, c.getX() + dx, c.getY() + 1, c.getZ() + dz);
                if (g != null) {
                    bases.add(g);
                }
            }
        }
        if (bases.isEmpty()) {
            Fx.msg(p, "No solid ground there");
            return;
        }
        Terrain.raise(l, bases, 4, 2, 100, null, ModParticles.EARTH);
        Fx.particles(l, ModParticles.EARTH, at.add(0, 0.5, 0), 40, 1.0, 0.1);
        Fx.sound(l, "minecraft:block.stone.break", at, 1.2f, 0.6f);
        Fx.later(2, () -> {
            for (LivingEntity e : Fx.near(l, p, at.add(0, 1, 0), 2.2)) {
                Fx.hurt(l, p, e, 6f);
                Fx.effect(l, e, "slowness", 4, 2);
            }
        });
    }

    private static void earthenArmor(ServerLevel l, ServerPlayer p) {
        Fx.effect(l, p, "resistance", 20, 1);
        Fx.effect(l, p, "absorption", 20, 2);
        Fx.ring(l, ModParticles.EARTH, p.position().add(0, 0.2, 0), 1.2, 24);
        Fx.ring(l, ModParticles.EARTH, p.position().add(0, 1.2, 0), 1.0, 24);
        Fx.sound(l, "minecraft:block.anvil.land", p.position(), 0.5f, 1.2f);
    }

    private static void quake(ServerLevel l, ServerPlayer p) {
        Vec3 c = p.position();
        Set<LivingEntity> hit = new HashSet<>();
        Fx.sound(l, "minecraft:entity.generic.explode", c, 0.6f, 0.6f);
        for (int i = 1; i <= 5; i++) {
            int k = i;
            Fx.later(k * 3, () -> {
                double r = k * 1.5;
                Fx.ring(l, ModParticles.EARTH, c.add(0, 0.3, 0), r, (int) (r * 10));
                Fx.ring(l, ModParticles.EARTH, c.add(0, 0.9, 0), r, (int) (r * 6));
                for (LivingEntity e : Fx.near(l, p, c.add(0, 1, 0), r + 0.8)) {
                    if (e.onGround() && hit.add(e)) {
                        Fx.hurt(l, p, e, 5f);
                        Fx.push(e, new Vec3(0, 0.7, 0));
                        Fx.effect(l, e, "slowness", 4, 1);
                    }
                }
            });
        }
    }

    private static void rockfall(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 20);
        for (int i = 0; i < 8; i++) {
            double ang = Math.random() * Math.PI * 2;
            double rad = Math.random() * 4;
            Vec3 pos = t.add(Math.cos(ang) * rad, 0, Math.sin(ang) * rad);
            Fx.later(i * 4, () -> Fx.particles(l, ModParticles.EARTH, pos.add(0, 0.1, 0), 6, 0.3, 0.0));
            Fx.later(10 + i * 4, () -> {
                for (int h = 0; h < 6; h++) {
                    Fx.particles(l, ModParticles.EARTH, pos.add(0, h, 0), 4, 0.2, 0.0);
                }
                Fx.particles(l, ModParticles.EARTH, pos.add(0, 0.4, 0), 25, 0.7, 0.08);
                Fx.sound(l, "minecraft:block.stone.break", pos, 0.8f, 0.7f);
                for (LivingEntity e : Fx.near(l, p, pos.add(0, 1, 0), 2)) {
                    Fx.hurt(l, p, e, 5f);
                    Fx.push(e, new Vec3(0, 0.45, 0));
                }
            });
        }
    }

    private static void earthWall(ServerLevel l, ServerPlayer p) {
        Vec3 h = Fx.flatLook(p);
        Vec3 side = new Vec3(-h.z, 0, h.x);
        List<BlockPos> bases = new ArrayList<>();
        for (int w = -2; w <= 2; w++) {
            Vec3 q = p.position().add(h.scale(2.5)).add(side.scale(w));
            BlockPos g = Terrain.groundTop(l, (int) Math.floor(q.x), (int) Math.floor(p.getY()) + 1, (int) Math.floor(q.z));
            if (g != null && !bases.contains(g)) {
                bases.add(g);
            }
        }
        if (bases.isEmpty()) {
            Fx.msg(p, "No solid ground there");
            return;
        }
        Terrain.raise(l, bases, 3, 2, 160, null, ModParticles.EARTH);
        Fx.sound(l, "minecraft:block.stone.break", p.position().add(h.scale(2.5)), 1f, 0.6f);
    }

    // =================================================================== ICE

    private static void frostBolt(ServerLevel l, ServerPlayer p) {
        Fx.beam(l, p, 16, ModParticles.ICE, e -> {
            Fx.hurt(l, p, e, 4f);
            Fx.effect(l, e, "slowness", 4, 2);
        });
        Vec3 end = Fx.target(l, p, 16);
        Fx.sound(l, "minecraft:block.glass.break", p.position(), 0.6f, 1.5f);
        Fx.later(3, () -> {
            Fx.particles(l, ModParticles.ICE, end, 30, 0.8, 0.08);
            Fx.sound(l, "minecraft:block.glass.break", end, 0.8f, 1.2f);
        });
    }

    private static void frostNova(ServerLevel l, ServerPlayer p) {
        Vec3 c = p.position().add(0, 1, 0);
        for (LivingEntity e : Fx.near(l, p, c, 5)) {
            Fx.hurt(l, p, e, 3f);
            Fx.effect(l, e, "slowness", 5, 3);
            Fx.effect(l, e, "mining_fatigue", 5, 1);
        }
        for (int i = 1; i <= 4; i++) {
            int k = i;
            Fx.later(k * 2, () -> Fx.ring(l, ModParticles.ICE, c, k * 1.3, k * 12));
        }
        Fx.sound(l, "minecraft:block.glass.break", c, 1f, 0.8f);
        Fx.later(30, () -> {
            Fx.particles(l, ModParticles.ICE, c, 80, 2.5, 0.2);
            Fx.sound(l, "minecraft:block.glass.break", c, 1.2f, 0.6f);
            for (LivingEntity e : Fx.near(l, p, c, 5.5)) {
                Fx.hurt(l, p, e, 4f);
            }
        });
    }

    private static void iceBridge(ServerLevel l, ServerPlayer p) {
        Vec3 h = Fx.flatLook(p);
        Vec3 side = new Vec3(-h.z, 0, h.x);
        Vec3 feet = p.position();
        List<BlockPos> placed = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            for (int w = -1; w <= 1; w++) {
                Vec3 q = feet.add(h.scale(i)).add(side.scale(w));
                BlockPos pos = BlockPos.containing(q.x, feet.y - 1, q.z);
                if (l.getBlockState(pos).isAir()) {
                    l.setBlock(pos, Blocks.ICE.defaultBlockState(), 3);
                    placed.add(pos);
                    Fx.particles(l, ModParticles.ICE, Vec3.atCenterOf(pos).add(0, 0.6, 0), 3, 0.2, 0.02);
                }
            }
        }
        Fx.sound(l, "minecraft:block.glass.place", feet.add(h.scale(4)), 1f, 1.2f);
        Fx.later(160, () -> {
            for (BlockPos pos : placed) {
                if (l.getBlockState(pos).is(Blocks.ICE)) {
                    l.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    Fx.particles(l, ModParticles.ICE, Vec3.atCenterOf(pos), 4, 0.3, 0.03);
                }
            }
        });
    }

    private static void glacialSpikes(ServerLevel l, ServerPlayer p) {
        Vec3 h = Fx.flatLook(p);
        Vec3 start = p.position();
        Set<LivingEntity> hit = new HashSet<>();
        Fx.sound(l, "minecraft:block.glass.break", start, 1f, 0.6f);
        for (int i = 1; i <= 10; i++) {
            int k = i;
            Fx.later(k * 2, () -> {
                Vec3 q = start.add(h.scale(k + 1));
                BlockPos g = Terrain.groundTop(l, (int) Math.floor(q.x), (int) Math.floor(start.y) + 1, (int) Math.floor(q.z));
                if (g == null) {
                    return;
                }
                for (LivingEntity e : Fx.near(l, p, q.add(0, 1, 0), 1.6)) {
                    if (hit.add(e)) {
                        Fx.hurt(l, p, e, 5f);
                        Fx.effect(l, e, "slowness", 3, 2);
                    }
                }
                Terrain.raise(l, List.of(g), 3, 1, 40, Blocks.PACKED_ICE.defaultBlockState(), ModParticles.ICE);
            });
        }
    }

    private static void blizzard(ServerLevel l, ServerPlayer p) {
        Vec3 t = Fx.aimPoint(l, p, 18);
        Fx.sound(l, "minecraft:block.glass.break", t, 1f, 0.5f);
        Fx.repeat(5, 25, i -> {
            Fx.particles(l, ModParticles.ICE, t.add(0, 2.5, 0), 35, 3.2, 0.0);
            Fx.ring(l, ModParticles.ICE, t.add(0, 0.2, 0), 5, 20);
            if (i % 2 == 0) {
                for (LivingEntity e : Fx.near(l, p, t.add(0, 1.5, 0), 5)) {
                    Fx.hurt(l, p, e, 1.5f);
                    Fx.effect(l, e, "slowness", 2, 1);
                }
            }
        });
    }
}
