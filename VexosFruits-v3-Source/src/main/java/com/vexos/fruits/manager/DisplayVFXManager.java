package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DisplayVFXManager {
    private final VexosFruits plugin;
    private final Set<Display> activeDisplays = ConcurrentHashMap.newKeySet();

    public DisplayVFXManager(VexosFruits plugin) { this.plugin = plugin; }

    public ItemStack createVfxItem(String modelKey) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setItemModel(new NamespacedKey("vexosfruits", modelKey));
        item.setItemMeta(meta);
        return item;
    }

    public ItemDisplay spawnModel(Location loc, String modelKey, float sx, float sy, float sz, Color glowColor) {
        if (loc == null || loc.getWorld() == null) return null;
        ItemDisplay display = loc.getWorld().spawn(loc, ItemDisplay.class, d -> {
            d.setItemStack(createVfxItem(modelKey));
            d.setPersistent(false);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setViewRange(1.8f);
            d.setTeleportDuration(1);
            d.setInterpolationDuration(2);
            d.setInterpolationDelay(0);
            d.setTransformation(new Transformation(
                    new Vector3f(), new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(sx, sy, sz), new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            if (glowColor != null) {
                d.setGlowing(true);
                d.setGlowColorOverride(glowColor);
            }
        });
        activeDisplays.add(display);
        return display;
    }

    public ItemDisplay spawnModel(Location loc, String modelKey, float scale, Color glowColor) {
        return spawnModel(loc, modelKey, scale, scale, scale, glowColor);
    }

    public BlockDisplay spawnBlockModel(Location loc, BlockData data, float sx, float sy, float sz, Color glowColor) {
        if (loc == null || loc.getWorld() == null) return null;
        BlockDisplay display = loc.getWorld().spawn(loc, BlockDisplay.class, d -> {
            d.setBlock(data);
            d.setPersistent(false);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setTeleportDuration(1);
            d.setInterpolationDuration(2);
            d.setTransformation(new Transformation(
                    new Vector3f(-sx / 2f, -sy / 2f, -sz / 2f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(sx, sy, sz),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
            if (glowColor != null) {
                d.setGlowing(true);
                d.setGlowColorOverride(glowColor);
            }
        });
        activeDisplays.add(display);
        return display;
    }

    public void setTransform(Display d, Vector3f trans, Quaternionf rot, Vector3f scale, int interpTicks) {
        if (d == null || !d.isValid()) return;
        d.setInterpolationDelay(0);
        d.setInterpolationDuration(Math.max(1, interpTicks));
        d.setTransformation(new Transformation(
                trans != null ? trans : new Vector3f(),
                rot != null ? rot : new Quaternionf(),
                scale != null ? scale : new Vector3f(1f, 1f, 1f),
                new Quaternionf()
        ));
    }

    public void spawnTemporaryModel(Location loc, String modelKey, float startScale, float endScale, int durationTicks, Color glowColor) {
        ItemDisplay d = spawnModel(loc, modelKey, startScale, glowColor);
        if (d == null) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (d.isValid()) setTransform(d, new Vector3f(), new Quaternionf(), new Vector3f(endScale, endScale, endScale), Math.max(2, durationTicks / 3));
        }, 1L);
        Bukkit.getScheduler().runTaskLater(plugin, () -> remove(d), durationTicks);
    }

    public void spawnExpandingRing(Location loc, String ringModelKey, float startScale, float endScale, int durationTicks, Color glowColor) {
        ItemDisplay d = spawnModel(loc, ringModelKey, startScale, 0.35f, startScale, glowColor);
        if (d == null) return;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (d.isValid()) {
                setTransform(d, new Vector3f(), new Quaternionf().rotateY(1.8f), new Vector3f(endScale, 0.35f, endScale), Math.max(2, durationTicks - 2));
            }
        }, 1L);
        Bukkit.getScheduler().runTaskLater(plugin, () -> remove(d), durationTicks);
    }

    public void spawnFlyingDebris(Location origin, Material mat, int count, double power) {
        if (origin == null || origin.getWorld() == null) return;
        BlockData data = mat.createBlockData();
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0 / count) * i;
            double spd = 0.28 + Math.random() * power * 0.25;
            double vx = Math.cos(ang) * spd, vz = Math.sin(ang) * spd, vy = 0.38 + Math.random() * 0.45;
            float sz = 0.55f + (float) Math.random() * 0.65f;
            Location pos = origin.clone().add(vx * 1.4, 0.3, vz * 1.4);
            BlockDisplay bd = spawnBlockModel(pos, data, sz, sz, sz, null);
            if (bd == null) continue;
            final double[] vel = {vx, vy, vz};
            final float[] rot = {0f};
            final int[] t = {0};
            var task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                if (!bd.isValid() || t[0] >= 18) { remove(bd); return; }
                pos.add(vel[0], vel[1], vel[2]);
                vel[1] -= 0.06;
                rot[0] += 0.35f;
                bd.teleport(pos);
                setTransform(bd, new Vector3f(-sz / 2f, -sz / 2f, -sz / 2f),
                        new Quaternionf().rotateXYZ(rot[0], rot[0] * 0.7f, 0f), new Vector3f(sz, sz, sz), 2);
                t[0]++;
            }, 0L, 1L);
            Bukkit.getScheduler().runTaskLater(plugin, () -> { task.cancel(); remove(bd); }, 20L);
        }
    }

    public void remove(Display d) {
        if (d == null) return;
        activeDisplays.remove(d);
        if (d.isValid()) d.remove();
    }

    public void shutdown() {
        activeDisplays.forEach(d -> { if (d.isValid()) d.remove(); });
        activeDisplays.clear();
    }
}
