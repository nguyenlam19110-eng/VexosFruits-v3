package com.vexos.fruits.skill.dough.v1;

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

public class RollerDonutSkill extends Skill {
    private final Map<UUID, BukkitTask> tasks = new ConcurrentHashMap<>();
    private final Map<UUID, ItemDisplay> displays = new ConcurrentHashMap<>();

    public RollerDonutSkill(VexosFruits plugin) {
        super(plugin, "roller_donut", "<gradient:#fff3d6:#e09f5a><bold>Roller Donut (V1)</bold></gradient>", FruitType.DOUGH, SkillSlot.F, Material.FEATHER, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Lăn nhanh trên mặt đất bằng bánh Donut bột kem.", "<yellow>Đánh thức (V2) → Scorching Donut (Lướt nước & leo tường)!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        if (tasks.containsKey(player.getUniqueId())) { cleanup(player); return true; }
        int maxTicks = (int) (plugin.getConfig().getDouble("skills.roller_donut.duration-seconds", 4.0) * 20);
        ItemDisplay wheel = plugin.getDisplayVFXManager().spawnModel(player.getLocation().add(0, 1.0, 0), "vfx_dough_wheel_v1", 2.3f, Color.fromRGB(255, 238, 205));
        if (wheel != null) displays.put(player.getUniqueId(), wheel);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= maxTicks || player.isInWater()) { cleanup(player); return; }
                Vector dir = player.getLocation().getDirection().setY(0).normalize().multiply(0.82);
                player.setVelocity(new Vector(dir.getX(), player.isOnGround() ? 0.05 : -0.18, dir.getZ()));
                Location loc = player.getLocation().add(0, 1.0, 0);
                if (wheel != null && wheel.isValid()) {
                    wheel.teleport(loc);
                    plugin.getDisplayVFXManager().setTransform(wheel, new Vector3f(), new Quaternionf().rotateX(ticks * 0.55f), new Vector3f(2.3f, 2.3f, 2.3f), 2);
                }
                if (ticks % 8 == 0) {
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, 2.1)) {
                        plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, false);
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
