package com.vexos.fruits.skill.gravity;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BoulderFlightSkill extends Skill {
    private final Map<UUID, BukkitTask> tasks = new ConcurrentHashMap<>();
    private final Map<UUID, ItemDisplay> boulders = new ConcurrentHashMap<>();

    public BoulderFlightSkill(VexosFruits plugin) {
        super(plugin, "boulder_flight", "<gradient:#c471ed:#6a11cb><bold>Boulder Flight</bold></gradient>", FruitType.GRAVITY, SkillSlot.F, Material.COBBLESTONE, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>Bay lượn tự do trên tảng thiên thạch 3D!", "<yellow>Shift + Chuột phải khi đang bay: <white>Ném thẳng tảng thiên thạch!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        if (tasks.containsKey(player.getUniqueId())) {
            cleanup(player);
            if (shiftVariant) {
                plugin.getProjectileManager().launchModelProjectile(
                        player, FruitType.GRAVITY, "vfx_gravity_meteor", 3.2f, Color.fromRGB(185, 70, 255),
                        player.getEyeLocation(), player.getLocation().getDirection(), 1.6, 26.0, 2.5, false, true,
                        null,
                        impact -> {
                            plugin.getSoundManager().playExplosion(FruitType.GRAVITY, impact);
                            plugin.getParticleManager().spawnExplosion(FruitType.GRAVITY, impact, 4.8);
                            for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, impact, 4.8)) {
                                plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true);
                            }
                        }
                );
            }
            return true;
        }
        int dur = (int) (plugin.getConfig().getDouble("skills.boulder_flight.duration-seconds", 8.0) * 20);
        plugin.getSoundManager().playCast(FruitType.GRAVITY, player.getLocation());
        ItemDisplay b = plugin.getDisplayVFXManager().spawnModel(player.getLocation().add(0, -0.8, 0), "vfx_gravity_meteor", 2.9f, Color.fromRGB(180, 65, 255));
        if (b != null) boulders.put(player.getUniqueId(), b);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= dur) { cleanup(player); return; }
                player.setVelocity(player.getLocation().getDirection().normalize().multiply(0.8));
                player.setFallDistance(0f);
                Location bLoc = player.getLocation().add(0, -0.85, 0);
                if (b != null && b.isValid()) {
                    b.teleport(bLoc);
                    plugin.getDisplayVFXManager().setTransform(b, new Vector3f(), new Quaternionf().rotateY(ticks * 0.15f), new Vector3f(2.9f, 1.3f, 2.9f), 2);
                }
                plugin.getParticleManager().spawnTrail(FruitType.GRAVITY, bLoc);
                ticks++;
            }
        }, 0L, 1L);
        tasks.put(player.getUniqueId(), task);
        return true;
    }

    @Override
    public void cleanup(Player p) {
        if (p == null) return;
        BukkitTask t = tasks.remove(p.getUniqueId());
        if (t != null) t.cancel();
        ItemDisplay b = boulders.remove(p.getUniqueId());
        if (b != null) plugin.getDisplayVFXManager().remove(b);
    }
}
