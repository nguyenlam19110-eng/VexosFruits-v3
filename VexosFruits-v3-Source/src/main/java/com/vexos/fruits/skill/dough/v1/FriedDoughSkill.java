package com.vexos.fruits.skill.dough.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public class FriedDoughSkill extends Skill {
    public FriedDoughSkill(VexosFruits plugin) {
        super(plugin, "fried_dough", "<gradient:#fff3d6:#e09f5a><bold>Fried Dough (V1)</bold></gradient>", FruitType.DOUGH, SkillSlot.Z, Material.CLAY_BALL, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Bắn quả cầu bột chiên phát nổ làm chậm mục tiêu.", "<yellow>Đánh thức (V2) → Missile Jab!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        plugin.getProjectileManager().launchModelProjectile(
                player, FruitType.DOUGH, "vfx_dough_orb", 2.1f, Color.fromRGB(255, 190, 90),
                player.getEyeLocation(), player.getLocation().getDirection(), 1.35, getRange(), 1.8, false, true,
                null,
                impact -> {
                    plugin.getSoundManager().playExplosion(FruitType.DOUGH, impact);
                    plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, impact, 4.0);
                    plugin.getDisplayVFXManager().spawnExpandingRing(impact, "vfx_buddha_ring", 0.8f, 4.2f, 10, Color.fromRGB(255, 200, 120));
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, impact, 4.0)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, false)) {
                            t.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 50, 2));
                        }
                    }
                }
        );
        return true;
    }
}
