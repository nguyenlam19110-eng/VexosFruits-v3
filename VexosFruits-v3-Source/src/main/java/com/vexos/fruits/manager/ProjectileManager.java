package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ProjectileManager {
    private final VexosFruits plugin;
    private final Set<BukkitTask> activeTasks = ConcurrentHashMap.newKeySet();

    public ProjectileManager(VexosFruits plugin) { this.plugin = plugin; }

    public void launchModelProjectile(
            Player caster, FruitType fruitType, String vfxModelKey, float scale, Color glowColor,
            Location start, Vector direction, double speed, double maxRange, double hitRadius,
            boolean pierceEntities, boolean spinZ,
            BiConsumer<LivingEntity, Location> onEntityHit, Consumer<Location> onBlockOrEnd
    ) {
        if (caster == null || start == null || start.getWorld() == null) return;
        Vector dir = direction.clone().normalize();
        Vector step = dir.clone().multiply(Math.max(0.3, speed));
        Location current = start.clone();
        current.setDirection(dir);
        int maxTicks = Math.max(1, (int) Math.ceil(maxRange / step.length()));
        ItemDisplay display = plugin.getDisplayVFXManager().spawnModel(current, vfxModelKey, scale, glowColor);

        final BukkitTask[] holder = new BukkitTask[1];
        holder[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!caster.isOnline() || ticks >= maxTicks || current.getWorld() == null) {
                    plugin.getDisplayVFXManager().remove(display);
                    if (onBlockOrEnd != null) onBlockOrEnd.accept(current.clone());
                    cancelTask(holder[0]);
                    return;
                }
                Location next = current.clone().add(step);
                if (!plugin.getDamageManager().hasLineOfSight(current, next) || next.getBlock().getType().isSolid()) {
                    plugin.getDisplayVFXManager().remove(display);
                    if (onBlockOrEnd != null) onBlockOrEnd.accept(current.clone());
                    cancelTask(holder[0]);
                    return;
                }
                current.add(step);
                current.setDirection(dir);
                if (display != null && display.isValid()) {
                    display.teleport(current);
                    if (spinZ) {
                        plugin.getDisplayVFXManager().setTransform(display, new Vector3f(),
                                new Quaternionf().rotateZ(ticks * 0.55f), new Vector3f(scale, scale, scale), 2);
                    }
                }
                plugin.getParticleManager().spawnTrail(fruitType, current);

                List<LivingEntity> hits = plugin.getDamageManager().getTargetsInRadius(caster, current, hitRadius);
                if (!hits.isEmpty()) {
                    for (LivingEntity target : hits) {
                        if (onEntityHit != null) onEntityHit.accept(target, current.clone());
                        if (!pierceEntities) {
                            plugin.getDisplayVFXManager().remove(display);
                            if (onBlockOrEnd != null) onBlockOrEnd.accept(current.clone());
                            cancelTask(holder[0]);
                            return;
                        }
                    }
                }
                ticks++;
            }
        }, 0L, 1L);
        activeTasks.add(holder[0]);
    }

    private void cancelTask(BukkitTask t) { if (t != null) { t.cancel(); activeTasks.remove(t); } }
    public void shutdown() { activeTasks.forEach(BukkitTask::cancel); activeTasks.clear(); }
}
