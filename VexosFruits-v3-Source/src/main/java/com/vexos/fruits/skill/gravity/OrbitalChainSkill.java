package com.vexos.fruits.skill.gravity;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;

public class OrbitalChainSkill extends Skill {
    public OrbitalChainSkill(VexosFruits plugin) {
        super(plugin, "orbital_chain", "<gradient:#c471ed:#6a11cb><bold>Orbital Chain</bold></gradient>", FruitType.GRAVITY, SkillSlot.X, Material.AMETHYST_SHARD, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>Triệu hồi 5 thiên thạch 3D quay quanh vai rồi bắn liên hoàn vào mục tiêu!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        int meteors = Math.max(3, plugin.getConfig().getInt("skills.orbital_chain.meteors", 5));
        plugin.getSoundManager().playCast(FruitType.GRAVITY, player.getLocation());

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int fired = 0;
            @Override
            public void run() {
                if (!player.isOnline() || fired >= meteors) { if (task[0] != null) task[0].cancel(); return; }
                double ang = fired * (Math.PI * 2.0 / meteors);
                Location start = player.getEyeLocation().clone().add(Math.cos(ang) * 2.2, 1.5, Math.sin(ang) * 2.2);
                Vector dir = player.getLocation().getDirection().normalize();
                plugin.getProjectileManager().launchModelProjectile(
                        player, FruitType.GRAVITY, "vfx_gravity_meteor", 2.2f, Color.fromRGB(185, 70, 255),
                        start, dir, 1.55, getRange(), 2.3, false, true,
                        null,
                        impact -> {
                            plugin.getSoundManager().playExplosion(FruitType.GRAVITY, impact);
                            plugin.getParticleManager().spawnExplosion(FruitType.GRAVITY, impact, 4.2);
                            for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, impact, 4.2)) {
                                if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                                    plugin.getStatusEffectManager().stunEntity(t, 1.2);
                                }
                            }
                        }
                );
                fired++;
            }
        }, 0L, 5L);
        return true;
    }
}
