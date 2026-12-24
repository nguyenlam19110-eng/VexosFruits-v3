package com.vexos.fruits.skill.buddha.v2;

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

public class RetributionDashSkill extends Skill {
    public RetributionDashSkill(VexosFruits plugin) {
        super(plugin, "retribution_dash", "<gradient:#fff7ad:#ff9900><bold>Retribution Dash ★</bold></gradient>", FruitType.BUDDHA, SkillSlot.F, Material.GOLDEN_BOOTS, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Lướt ánh sáng vàng tóm lấy kẻ địch rồi đập nát xuống đất!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Vector dir = player.getLocation().getDirection().setY(0).normalize();
        if (dir.lengthSquared() < 0.01) dir = new Vector(1, 0, 0);
        final Vector dash = dir;
        plugin.getSoundManager().playCast(FruitType.BUDDHA, player.getLocation());

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= 15) { if (task[0] != null) task[0].cancel(); return; }
                player.setVelocity(dash.clone().multiply(1.5).setY(0.1));
                Location loc = player.getLocation().add(0, 1.3, 0);
                plugin.getDisplayVFXManager().spawnTemporaryModel(loc, "vfx_buddha_orb", 2.0f, 0.2f, 8, Color.fromRGB(255, 220, 40));
                plugin.getParticleManager().spawnTrail(FruitType.BUDDHA, loc);

                List<LivingEntity> hits = plugin.getDamageManager().getTargetsInRadius(player, loc, 3.2);
                if (!hits.isEmpty()) {
                    LivingEntity v = hits.get(0);
                    Location slam = v.getLocation();
                    plugin.getSoundManager().playExplosion(FruitType.BUDDHA, slam);
                    plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, slam, 5.5);
                    plugin.getDisplayVFXManager().spawnExpandingRing(slam, "vfx_buddha_ring", 1.2f, 6.5f, 12, Color.fromRGB(255, 220, 40));
                    plugin.getDisplayVFXManager().spawnFlyingDebris(slam, Material.GOLD_BLOCK, 10, 1.5);
                    if (plugin.getDamageManager().applySkillDamage(player, v, getDamage(), true, false)) {
                        plugin.getStatusEffectManager().stunEntity(v, 1.8);
                        v.setVelocity(dash.clone().multiply(1.3).setY(0.7));
                    }
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                ticks++;
            }
        }, 0L, 1L);
        return true;
    }
}
