package com.vexos.fruits.skill.buddha.v1;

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
import org.bukkit.util.Vector;

import java.util.List;

public class BuddhaLeapSkill extends Skill {
    public BuddhaLeapSkill(VexosFruits plugin) {
        super(plugin, "buddha_leap", "<gradient:#ffe259:#ffa751><bold>Buddha Leap (V1)</bold></gradient>", FruitType.BUDDHA, SkillSlot.C, Material.GOLDEN_BOOTS, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Nhảy vọt lên cao rồi rơi xuống đập nát mặt đất tại điểm hạ cánh!", "<yellow>Đánh thức (V2) → Light of Annihilation!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Vector dir = player.getLocation().getDirection().setY(0).normalize().multiply(1.25).setY(1.05);
        player.setVelocity(dir);
        plugin.getSoundManager().playCast(FruitType.BUDDHA, player.getLocation());

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            player.setVelocity(new Vector(0, -1.2, 0));
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!player.isOnline()) return;
                Location slam = player.getLocation();
                plugin.getSoundManager().playExplosion(FruitType.BUDDHA, slam);
                plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, slam, 6.5);
                plugin.getDisplayVFXManager().spawnExpandingRing(slam, "vfx_buddha_ring", 1.2f, 7.5f, 12, Color.fromRGB(255, 220, 40));
                plugin.getDisplayVFXManager().spawnFlyingDebris(slam, Material.GOLD_BLOCK, 8, 1.4);
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, slam, 6.5)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, false)) {
                        t.setVelocity(new Vector(0, 0.75, 0));
                    }
                }
            }, 9L);
        }, 10L);
        return true;
    }
}
