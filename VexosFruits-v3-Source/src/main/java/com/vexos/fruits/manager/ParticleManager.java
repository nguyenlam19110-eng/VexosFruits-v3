package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;

public class ParticleManager {
    private final VexosFruits plugin;
    private static final Particle.DustOptions DOUGH_CREAM = new Particle.DustOptions(Color.fromRGB(255, 244, 222), 1.8f);
    private static final Particle.DustOptions DOUGH_HAKI = new Particle.DustOptions(Color.fromRGB(220, 45, 30), 1.9f);
    private static final Particle.DustOptions ICE_CYAN = new Particle.DustOptions(Color.fromRGB(115, 238, 255), 1.8f);
    private static final Particle.DustOptions BUDDHA_GOLD = new Particle.DustOptions(Color.fromRGB(255, 220, 40), 2.0f);
    private static final Particle.DustOptions GRAVITY_VIOLET = new Particle.DustOptions(Color.fromRGB(175, 65, 255), 2.0f);
    private static final BlockData ICE_BLOCK = Material.BLUE_ICE.createBlockData();
    private static final BlockData DOUGH_BLOCK = Material.SMOOTH_SANDSTONE.createBlockData();
    private static final BlockData OBSIDIAN_BLOCK = Material.CRYING_OBSIDIAN.createBlockData();

    public ParticleManager(VexosFruits plugin) { this.plugin = plugin; }

    private int sc(int n) {
        double d = Math.max(0.25, Math.min(2.0, plugin.getConfig().getDouble("settings.particle-density", 1.0)));
        return Math.max(1, (int) Math.round(n * d));
    }

    public void spawnExplosion(FruitType type, Location loc, double radius) {
        if (loc == null || loc.getWorld() == null) return;
        World w = loc.getWorld();
        double s = Math.max(0.5, radius * 0.45);
        w.spawnParticle(Particle.EXPLOSION, loc, sc(4), s * 0.5, s * 0.4, s * 0.5, 0);
        w.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 1, 0, 0, 0, 0);
        switch (type) {
            case DOUGH -> {
                w.spawnParticle(Particle.DUST, loc, sc(32), s, s, s, 0.05, DOUGH_CREAM);
                w.spawnParticle(Particle.DUST, loc, sc(20), s * 0.8, s * 0.7, s * 0.8, 0.05, DOUGH_HAKI);
                w.spawnParticle(Particle.FLAME, loc, sc(22), s * 0.7, s * 0.6, s * 0.7, 0.12);
                w.spawnParticle(Particle.BLOCK, loc, sc(20), s, s * 0.6, s, 0.15, DOUGH_BLOCK);
            }
            case ICE -> {
                w.spawnParticle(Particle.DUST, loc, sc(35), s, s, s, 0.05, ICE_CYAN);
                w.spawnParticle(Particle.SNOWFLAKE, loc, sc(38), s, s * 0.8, s, 0.12);
                w.spawnParticle(Particle.BLOCK, loc, sc(28), s, s * 0.6, s, 0.18, ICE_BLOCK);
            }
            case BUDDHA -> {
                w.spawnParticle(Particle.DUST, loc, sc(40), s, s, s, 0.05, BUDDHA_GOLD);
                w.spawnParticle(Particle.END_ROD, loc, sc(32), s, s, s, 0.15);
                w.spawnParticle(Particle.WAX_ON, loc, sc(25), s, s * 0.8, s, 0.2);
            }
            case GRAVITY -> {
                w.spawnParticle(Particle.DUST, loc, sc(40), s, s, s, 0.05, GRAVITY_VIOLET);
                w.spawnParticle(Particle.REVERSE_PORTAL, loc, sc(36), s, s * 0.7, s, 0.15);
                w.spawnParticle(Particle.WITCH, loc, sc(26), s, s * 0.7, s, 0.08);
                w.spawnParticle(Particle.BLOCK, loc, sc(25), s, s * 0.6, s, 0.18, OBSIDIAN_BLOCK);
                w.spawnParticle(Particle.LAVA, loc, sc(12), s * 0.6, s * 0.4, s * 0.6, 0.1);
            }
        }
    }

    public void spawnRing(FruitType type, Location center, double radius, int points) {
        if (center == null || center.getWorld() == null) return;
        int n = Math.max(10, sc(points));
        double step = (Math.PI * 2.0) / n;
        for (int i = 0; i < n; i++) {
            double a = i * step;
            spawnTrail(type, center.clone().add(Math.cos(a) * radius, 0.2, Math.sin(a) * radius));
        }
    }

    public void spawnTrail(FruitType type, Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        World w = loc.getWorld();
        switch (type) {
            case DOUGH -> {
                w.spawnParticle(Particle.DUST, loc, 2, 0.15, 0.15, 0.15, 0, DOUGH_CREAM);
                w.spawnParticle(Particle.DUST, loc, 1, 0.15, 0.15, 0.15, 0, DOUGH_HAKI);
            }
            case ICE -> {
                w.spawnParticle(Particle.DUST, loc, 2, 0.15, 0.15, 0.15, 0, ICE_CYAN);
                w.spawnParticle(Particle.SNOWFLAKE, loc, 2, 0.18, 0.18, 0.18, 0.02);
            }
            case BUDDHA -> {
                w.spawnParticle(Particle.DUST, loc, 2, 0.18, 0.18, 0.18, 0, BUDDHA_GOLD);
                w.spawnParticle(Particle.END_ROD, loc, 1, 0.15, 0.15, 0.15, 0.02);
            }
            case GRAVITY -> {
                w.spawnParticle(Particle.DUST, loc, 2, 0.18, 0.18, 0.18, 0, GRAVITY_VIOLET);
                w.spawnParticle(Particle.PORTAL, loc, 3, 0.2, 0.2, 0.2, 0.1);
            }
        }
    }
}
