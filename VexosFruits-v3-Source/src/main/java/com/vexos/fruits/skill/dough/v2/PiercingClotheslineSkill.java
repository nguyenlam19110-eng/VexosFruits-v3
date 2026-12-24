package com.vexos.fruits.skill.dough.v2;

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

import java.util.ArrayList;
import java.util.List;

public class PiercingClotheslineSkill extends Skill {
    public PiercingClotheslineSkill(VexosFruits plugin) {
        super(plugin, "piercing_clothesline", "<gradient:#fff3d6:#ff5500><bold>Piercing Clothesline ★</bold></gradient>", FruitType.DOUGH, SkillSlot.C, Material.HONEYCOMB, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "<gold>[V2 AWAKENED] <gray>Biến thành bánh Donut gai rực lửa lao đi cuốn theo kẻ địch,",
                "<gray>bật cao lên trời rồi đập mạnh xuống đất tạo vụ nổ Haki cực lớn!"
        );
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        ItemDisplay donut = plugin.getDisplayVFXManager().spawnModel(player.getLocation().add(0, 1.3, 0), "vfx_dough_donut", 3.8f, Color.fromRGB(255, 110, 25));
        List<LivingEntity> grabbed = new ArrayList<>();

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= 26) {
                    Location slam = player.getLocation();
                    plugin.getDisplayVFXManager().remove(donut);
                    plugin.getSoundManager().playExplosion(FruitType.DOUGH, slam);
                    plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, slam, 7.0);
                    plugin.getDisplayVFXManager().spawnExpandingRing(slam, "vfx_buddha_ring", 1.5f, 8.0f, 14, Color.fromRGB(255, 90, 25));
                    plugin.getDisplayVFXManager().spawnFlyingDebris(slam, Material.SMOOTH_SANDSTONE, 14, 1.8);
                    for (LivingEntity v : plugin.getDamageManager().getTargetsInRadius(player, slam, 6.5)) {
                        if (plugin.getDamageManager().applySkillDamage(player, v, getDamage(), true, false)) {
                            plugin.getStatusEffectManager().stunEntity(v, 2.0);
                            v.setVelocity(new Vector(0, 0.9, 0));
                        }
                    }
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                Vector fwd = player.getLocation().getDirection().setY(0).normalize().multiply(1.2);
                double vy = (ticks >= 16 && ticks < 21) ? 0.55 : (ticks >= 21 ? -0.95 : -0.05);
                player.setVelocity(new Vector(fwd.getX(), vy, fwd.getZ()));
                Location pLoc = player.getLocation().add(0, 1.3, 0);
                if (donut != null && donut.isValid()) {
                    donut.teleport(pLoc);
                    plugin.getDisplayVFXManager().setTransform(donut, new Vector3f(), new Quaternionf().rotateX(ticks * 0.7f), new Vector3f(3.8f, 3.8f, 3.8f), 2);
                }
                plugin.getParticleManager().spawnTrail(FruitType.DOUGH, pLoc);
                for (LivingEntity near : plugin.getDamageManager().getTargetsInRadius(player, pLoc, 3.8)) {
                    if (!grabbed.contains(near)) grabbed.add(near);
                }
                for (LivingEntity g : grabbed) {
                    if (g.isValid() && !g.isDead()) {
                        Location orbit = pLoc.clone().add(Math.cos(ticks * 0.8) * 1.6, 0.3, Math.sin(ticks * 0.8) * 1.6);
                        g.setVelocity(orbit.toVector().subtract(g.getLocation().toVector()).multiply(0.85));
                    }
                }
                ticks++;
            }
        }, 0L, 1L);
        return true;
    }
}
