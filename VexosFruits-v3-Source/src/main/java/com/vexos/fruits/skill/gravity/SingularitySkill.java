package com.vexos.fruits.skill.gravity;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class SingularitySkill extends Skill {
    public SingularitySkill(VexosFruits plugin) {
        super(plugin, "gravity_singularity", "<gradient:#c471ed:#6a11cb><bold>Singularity</bold></gradient>", FruitType.GRAVITY, SkillSlot.Z, Material.ENDER_PEARL, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>Phóng Hố Đen 3D xoay tròn hút mọi kẻ địch trên đường bay rồi phát nổ!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.GRAVITY, player.getLocation());
        plugin.getProjectileManager().launchModelProjectile(
                player, FruitType.GRAVITY, "vfx_gravity_blackhole", 3.4f, Color.fromRGB(180, 65, 255),
                player.getEyeLocation(), player.getLocation().getDirection(), 1.1, getRange(), 4.8, true, true,
                (target, orbLoc) -> {
                    Vector pull = orbLoc.toVector().subtract(target.getLocation().toVector()).normalize().multiply(0.8);
                    target.setVelocity(pull);
                    plugin.getStatusEffectManager().stunEntity(target, 0.8);
                },
                end -> {
                    plugin.getSoundManager().playExplosion(FruitType.GRAVITY, end);
                    plugin.getParticleManager().spawnExplosion(FruitType.GRAVITY, end, 6.0);
                    plugin.getDisplayVFXManager().spawnExpandingRing(end, "vfx_gravity_ring", 1.2f, 7.0f, 12, Color.fromRGB(185, 70, 255));
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, end, 6.0)) {
                        plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true);
                    }
                }
        );
        return true;
    }
}
