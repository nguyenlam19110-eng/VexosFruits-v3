package com.vexos.fruits.skill.dough.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class StickyDoughSkill extends Skill {
    public StickyDoughSkill(VexosFruits plugin) {
        super(plugin, "sticky_dough", "<gradient:#fff3d6:#e09f5a><bold>Sticky Dough (V1)</bold></gradient>", FruitType.DOUGH, SkillSlot.X, Material.SLIME_BALL, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Vươn cánh tay bột tóm lấy mục tiêu kéo về rồi đập xuống đất.", "<yellow>Đánh thức (V2) → Pastry River!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        plugin.getProjectileManager().launchModelProjectile(
                player, FruitType.DOUGH, "vfx_dough_fist_v1", 2.3f, Color.fromRGB(255, 238, 205),
                player.getEyeLocation(), player.getLocation().getDirection(), 1.5, getRange(), 2.0, false, false,
                (target, hitLoc) -> {
                    plugin.getStatusEffectManager().stunEntity(target, 1.5);
                    Vector pull = player.getLocation().add(player.getLocation().getDirection().multiply(2.0))
                            .toVector().subtract(target.getLocation().toVector()).multiply(0.85).setY(0.55);
                    target.setVelocity(pull);
                    plugin.getDamageManager().applySkillDamage(player, target, getDamage() * 0.4, false, false);

                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (!player.isOnline() || !target.isValid() || target.isDead()) return;
                        target.setVelocity(new Vector(0, -1.3, 0));
                        plugin.getSoundManager().playExplosion(FruitType.DOUGH, target.getLocation());
                        plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, target.getLocation(), 3.8);
                        plugin.getDamageManager().applySkillDamage(player, target, getDamage() * 0.7, false, false);
                    }, 10L);
                },
                null
        );
        return true;
    }
}
