package com.vexos.fruits.skill.dough.v2;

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

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ScorchingDonutSkill extends Skill {
    private final Map<UUID, BukkitTask> tasks = new ConcurrentHashMap<>();
    private final Map<UUID, ItemDisplay> displays = new ConcurrentHashMap<>();

    public ScorchingDonutSkill(VexosFruits plugin) {
        super(plugin, "scorching_donut", "<gradient:#ff9a00:#ff2200><bold>Scorching Donut ★</bold></gradient>", FruitType.DOUGH, SkillSlot.F, Material.BLAZE_POWDER, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "<gold>[V2 AWAKENED] <gray>Bánh Donut gai rực lửa lăn siêu tốc leo tường & lướt mặt nước!",
                "<gray>Gây sát thương đốt cháy kẻ địch bị cán qua. Bấm lại để dừng."
        );
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        if (tasks.containsKey(player.getUniqueId())) { cleanup(player); return true; }
        int maxTicks = (int) (plugin.getConfig().getDouble("skills.scorching_donut.duration-seconds", 6.0) * 20);
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());

        ItemDisplay donut = plugin.getDisplayVFXManager().spawnModel(player.getLocation().add(0, 1.0, 0), "vfx_dough_donut", 2.9f, Color.fromRGB(255, 95, 20));
        if (donut != null) displays.put(player.getUniqueId(), donut);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= maxTicks) { cleanup(player); return; }
                Vector dir = player.getLocation().getDirection().setY(0).normalize().multiply(1.15);
                boolean water = player.getLocation().getBlock().isLiquid() || player.getLocation().clone().add(0, -0.45, 0).getBlock().isLiquid();
                double vy = water ? 0.22 : (player.isOnGround() ? 0.08 : -0.15);
                if (player.getLocation().clone().add(dir.clone().normalize()).getBlock().getType().isSolid()) vy = 0.52;
                player.setVelocity(new Vector(dir.getX(), vy, dir.getZ()));

                Location loc = player.getLocation().add(0, 1.0, 0);
                if (donut != null && donut.isValid()) {
                    donut.teleport(loc);
                    plugin.getDisplayVFXManager().setTransform(donut, new Vector3f(), new Quaternionf().rotateX(ticks * 0.75f), new Vector3f(2.9f, 2.9f, 2.9f), 2);
                }
                loc.getWorld().spawnParticle(Particle.FLAME, loc, 5, 0.45, 0.3, 0.45, 0.03);
                plugin.getParticleManager().spawnTrail(FruitType.DOUGH, loc);

                if (ticks % 6 == 0) {
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, 2.6)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, false)) t.setFireTicks(40);
                    }
                }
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
        ItemDisplay d = displays.remove(p.getUniqueId());
        if (d != null) plugin.getDisplayVFXManager().remove(d);
    }
}
