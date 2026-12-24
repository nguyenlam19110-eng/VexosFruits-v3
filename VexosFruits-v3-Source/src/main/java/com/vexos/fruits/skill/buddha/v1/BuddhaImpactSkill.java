package com.vexos.fruits.skill.buddha.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class BuddhaImpactSkill extends Skill {
    public BuddhaImpactSkill(VexosFruits plugin) {
        super(plugin, "buddha_impact", "<gradient:#ffe259:#ffa751><bold>Impact (V1)</bold></gradient>", FruitType.BUDDHA, SkillSlot.X, Material.GOLD_INGOT, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Đập mạnh xuống mặt đất tạo sóng xung kích ánh sáng vàng.", "<yellow>Đánh thức (V2) → Heavenly Impact!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location loc = player.getLocation();
        double r = getRange();
        plugin.getSoundManager().playExplosion(FruitType.BUDDHA, loc);
        plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, loc, r);
        plugin.getDisplayVFXManager().spawnExpandingRing(loc, "vfx_buddha_ring", 1.0f, (float) r * 1.1f, 12, Color.fromRGB(255, 220, 40));
        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, r)) {
            if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, false)) {
                t.setVelocity(t.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.3).setY(0.55));
            }
        }
        return true;
    }
}
