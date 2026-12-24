package com.vexos.fruits.skill.buddha.v2;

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
import org.bukkit.util.Vector;

import java.util.List;

public class HeavenlyImpactSkill extends Skill {
    public HeavenlyImpactSkill(VexosFruits plugin) {
        super(plugin, "heavenly_impact", "<gradient:#fff7ad:#ff9900><bold>Heavenly Impact ★</bold></gradient>", FruitType.BUDDHA, SkillSlot.X, Material.GOLD_INGOT, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Tụ cầu ánh sáng vàng chói lọi đập xuống đất nổ địa chấn cực đại!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location center = player.getLocation().clone();
        double r = getRange();
        plugin.getSoundManager().playCast(FruitType.BUDDHA, center);
        ItemDisplay orb = plugin.getDisplayVFXManager().spawnModel(center.clone().add(0, 2.5, 0), "vfx_buddha_orb", 3.0f, Color.fromRGB(255, 225, 45));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.getDisplayVFXManager().remove(orb);
            if (!player.isOnline()) return;
            Location slam = player.getLocation().clone();
            plugin.getSoundManager().playExplosion(FruitType.BUDDHA, slam);
            plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, slam.clone().add(0, 1.0, 0), r);
            plugin.getDisplayVFXManager().spawnTemporaryModel(slam.clone().add(0, 1.5, 0), "vfx_buddha_dome", 1.8f, 8.5f, 18, Color.fromRGB(255, 220, 40));
            plugin.getDisplayVFXManager().spawnExpandingRing(slam, "vfx_buddha_ring", 1.5f, (float) r * 1.25f, 14, Color.fromRGB(255, 220, 40));
            plugin.getDisplayVFXManager().spawnFlyingDebris(slam, Material.GOLD_BLOCK, 12, 1.7);
            for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, slam, r)) {
                if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, false)) {
                    t.setVelocity(t.getLocation().toVector().subtract(slam.toVector()).normalize().multiply(1.65).setY(0.8));
                }
            }
        }, 8L);
        return true;
    }
}
