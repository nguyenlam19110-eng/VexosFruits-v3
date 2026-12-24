package com.vexos.fruits.skill.gravity;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public class AsteroidCrashSkill extends Skill {
    public AsteroidCrashSkill(VexosFruits plugin) {
        super(plugin, "asteroid_crash", "<gradient:#ff4b2b:#8e2de2><bold>Asteroid Crash</bold></gradient>", FruitType.GRAVITY, SkillSlot.V, Material.DRAGON_BREATH, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>Kéo Tiểu Hành Tinh 3D khổng lồ bốc cháy từ vũ trụ giáng thẳng xuống!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        var hit = player.rayTraceBlocks(getRange());
        Location impact = hit != null ? hit.getHitPosition().toLocation(player.getWorld())
                : player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(16.0));
        Location sky = impact.clone().add(0, 24.0, 0);
        double blast = plugin.getConfig().getDouble("skills.asteroid_crash.radius", 10.5);

        plugin.getSoundManager().playCast(FruitType.GRAVITY, impact);
        plugin.getDisplayVFXManager().spawnExpandingRing(impact, "vfx_gravity_ring", (float) blast, 1.5f, 20, Color.fromRGB(185, 70, 255));
        ItemDisplay asteroid = plugin.getDisplayVFXManager().spawnModel(sky, "vfx_gravity_meteor", 8.5f, Color.fromRGB(255, 85, 30));

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            final int fall = 20;
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= fall) {
                    plugin.getDisplayVFXManager().remove(asteroid);
                    plugin.getSoundManager().playExplosion(FruitType.GRAVITY, impact);
                    plugin.getParticleManager().spawnExplosion(FruitType.GRAVITY, impact.clone().add(0, 1.5, 0), blast);
                    plugin.getDisplayVFXManager().spawnExpandingRing(impact, "vfx_gravity_ring", 2.0f, (float) blast * 1.25f, 18, Color.fromRGB(255, 90, 30));
                    plugin.getDisplayVFXManager().spawnFlyingDebris(impact, Material.MAGMA_BLOCK, 18, 2.3);
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, impact, blast)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                            t.setVelocity(t.getLocation().toVector().subtract(impact.toVector()).normalize().multiply(1.9).setY(1.0));
                        }
                    }
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                double p = (double) ticks / fall;
                Location cur = sky.clone().add(0, -24.0 * p, 0);
                if (asteroid != null && asteroid.isValid()) {
                    asteroid.teleport(cur);
                    plugin.getDisplayVFXManager().setTransform(asteroid, new Vector3f(),
                            new Quaternionf().rotateXYZ(ticks * 0.25f, ticks * 0.2f, 0f), new Vector3f(8.5f, 8.5f, 8.5f), 2);
                }
                cur.getWorld().spawnParticle(Particle.FLAME, cur, 16, 2.6, 2.6, 2.6, 0.08);
                plugin.getParticleManager().spawnTrail(FruitType.GRAVITY, cur);
                ticks++;
            }
        }, 0L, 1L);
        return true;
    }
}
