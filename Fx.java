package com.elementaltomes;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Helpers shared by all spells. Anything likely to drift between Minecraft versions
 * (sounds, potion effects, lightning, teleporting) goes through vanilla commands on purpose.
 */
final class Fx {
    private Fx() {}

    static String f(double d) {
        return String.format(Locale.ROOT, "%.2f", d);
    }

    /** Runs a command as the server, in the given dimension, with no chat output. */
    static void cmd(ServerLevel level, String command) {
        MinecraftServer server = level.getServer();
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
    }

    static void sound(ServerLevel l, String sound, Vec3 p, float volume, float pitch) {
        cmd(l, "playsound " + sound + " player @a " + f(p.x) + " " + f(p.y) + " " + f(p.z) + " " + volume + " " + pitch);
    }

    static void effect(ServerLevel l, LivingEntity e, String effect, int seconds, int amplifier) {
        cmd(l, "effect give " + e.getUUID() + " minecraft:" + effect + " " + seconds + " " + amplifier + " true");
    }

    static void tpTo(ServerLevel l, Entity e, Vec3 pos) {
        cmd(l, "tp " + e.getUUID() + " " + f(pos.x) + " " + f(pos.y) + " " + f(pos.z));
    }

    static void msg(ServerPlayer p, String text) {
        p.displayClientMessage(Component.literal(text), true);
    }

    static void later(int ticks, Runnable r) {
        Scheduler.later(ticks, r);
    }

    /** Runs step(0), step(1)... step(times-1), every `every` ticks. */
    static void repeat(int every, int times, IntConsumer step) {
        for (int i = 0; i < times; i++) {
            int k = i;
            Scheduler.later(k * every, () -> step.accept(k));
        }
    }

    static boolean valid(ServerPlayer p) {
        return p.isAlive() && !p.isRemoved();
    }

    static void particles(ServerLevel l, ParticleOptions p, Vec3 at, int count, double spread, double speed) {
        l.sendParticles(p, at.x, at.y, at.z, count, spread, spread, spread, speed);
    }

    static void ring(ServerLevel l, ParticleOptions p, Vec3 c, double radius, int count) {
        for (int i = 0; i < count; i++) {
            double a = 2 * Math.PI * i / count;
            l.sendParticles(p, c.x + Math.cos(a) * radius, c.y, c.z + Math.sin(a) * radius, 1, 0.05, 0.05, 0.05, 0.0);
        }
    }

    static void arc(ServerLevel l, ParticleOptions p, Vec3 a, Vec3 b) {
        Vec3 d = b.subtract(a);
        int steps = Math.max(2, (int) (d.length() * 3));
        for (int i = 0; i <= steps; i++) {
            Vec3 pt = a.add(d.scale((double) i / steps));
            l.sendParticles(p, pt.x, pt.y, pt.z, 1, 0.08, 0.08, 0.08, 0.0);
        }
    }

    /** Living things within r of c, excluding the caster. */
    static List<LivingEntity> near(ServerLevel l, ServerPlayer caster, Vec3 c, double r) {
        AABB box = new AABB(c.x - r, c.y - r, c.z - r, c.x + r, c.y + r, c.z + r);
        return l.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != caster && e.isAlive()
                        && e.position().add(0, e.getBbHeight() / 2, 0).distanceToSqr(c) <= r * r);
    }

    static Vec3 center(LivingEntity e) {
        return e.position().add(0, e.getBbHeight() / 2, 0);
    }

    static void hurt(ServerLevel l, ServerPlayer caster, LivingEntity target, float amount) {
        target.hurtServer(l, l.damageSources().indirectMagic(caster, caster), amount);
    }

    static void push(Entity e, Vec3 velocity) {
        e.setDeltaMovement(e.getDeltaMovement().add(velocity));
        e.hurtMarked = true;
    }

    /** First solid block along dir within range, or the far end of the range. */
    static Vec3 targetDir(ServerLevel l, ServerPlayer p, Vec3 dir, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(dir.scale(range));
        BlockHitResult hit = l.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
    }

    static Vec3 target(ServerLevel l, ServerPlayer p, double range) {
        return targetDir(l, p, p.getLookAngle(), range);
    }

    /** The living thing closest to the crosshair within range, or null. */
    static LivingEntity aimed(ServerLevel l, ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition();
        Vec3 dir = p.getLookAngle();
        LivingEntity best = null;
        double bestDist = range;
        for (LivingEntity e : near(l, p, eye.add(dir.scale(range / 2)), range / 2 + 2)) {
            Vec3 to = center(e).subtract(eye);
            double d = to.length();
            if (d < 0.1 || d > range || to.normalize().dot(dir) < 0.95) {
                continue;
            }
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }

    /** The aimed-at creature's feet, or else where the crosshair lands. */
    static Vec3 aimPoint(ServerLevel l, ServerPlayer p, double range) {
        LivingEntity t = aimed(l, p, range);
        return t != null ? t.position() : target(l, p, range);
    }

    /** Flat (horizontal) look direction, never zero. */
    static Vec3 flatLook(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        Vec3 h = new Vec3(look.x, 0, look.z);
        return h.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : h.normalize();
    }

    /** A line of particles from the caster's eyes; onHit runs once for each creature the line touches. */
    static void beamDir(ServerLevel l, ServerPlayer p, Vec3 dir, double range, ParticleOptions trail,
                        Consumer<LivingEntity> onHit) {
        Vec3 start = p.getEyePosition().add(0, -0.2, 0);
        double len = targetDir(l, p, dir, range).subtract(start).length();
        Set<LivingEntity> hit = new HashSet<>();
        for (double d = 0.8; d <= len; d += 0.5) {
            Vec3 pt = start.add(dir.scale(d));
            l.sendParticles(trail, pt.x, pt.y, pt.z, 1, 0.04, 0.04, 0.04, 0.0);
            for (LivingEntity e : near(l, p, pt, 1.2)) {
                if (hit.add(e)) {
                    onHit.accept(e);
                }
            }
        }
    }

    static void beam(ServerLevel l, ServerPlayer p, double range, ParticleOptions trail, Consumer<LivingEntity> onHit) {
        beamDir(l, p, p.getLookAngle(), range, trail, onHit);
    }
}
