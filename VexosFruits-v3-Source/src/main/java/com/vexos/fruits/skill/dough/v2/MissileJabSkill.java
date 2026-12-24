package com.vexos.fruits.skill.dough.v2;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.List;

public class MissileJabSkill extends Skill {
    public MissileJabSkill(VexosFruits plugin) {
        super(plugin, "missile_jab", "<gradient:#fff3d6:#ff5500><bold>Missile Jab ★</bold></gradient>", FruitType.DOUGH, SkillSlot.Z, Material.FIRE_CHARGE, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "<gold>[V2 AWAKENED] <gray>Cánh tay biến thành tên lửa Haki rực lửa,",
                "<gray>kéo lê kẻ địch theo quỹ đạo rồi phát nổ vòng sóng cực đại!",
                "<yellow>Shift + Chuột phải: <white>Tên lửa Overcharge khổng lồ + giật lùi."
        );
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        float scale = shiftVariant ? 4.4f : 3.0f;
        double blast = shiftVariant ? 6.8 : 4.8;
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        if (shiftVariant) player.setVelocity(player.getLocation().getDirection().multiply(-0.75).setY(0.32));

        plugin.getProjectileManager().launchModelProjectile(
                player, FruitType.DOUGH, "vfx_dough_missile", scale, Color.fromRGB(255, 95, 25),
                player.getEyeLocation(), player.getLocation().getDirection(), shiftVariant ? 1.9 : 1.65, getRange(), 2.4, true, true,
                (target, loc) -> {
                    target.setVelocity(player.getLocation().getDirection().normalize().multiply(1.25).setY(0.18));
                    plugin.getStatusEffectManager().stunEntity(target, 0.8);
                    plugin.getDamageManager().applySkillDamage(player, target, getDamage() * 0.35, true, false);
                },
                end -> {
                    plugin.getSoundManager().playExplosion(FruitType.DOUGH, end);
                    plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, end, blast);
                    plugin.getDisplayVFXManager().spawnExpandingRing(end, "vfx_buddha_ring", 1.2f, (float) blast * 1.15f, 12, Color.fromRGB(255, 100, 20));
                    plugin.getDisplayVFXManager().spawnFlyingDebris(end, Material.SMOOTH_SANDSTONE, 10, 1.6);
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, end, blast)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage() * (shiftVariant ? 1.25 : 1.0), true, false)) {
                            plugin.getStatusEffectManager().stunEntity(t, 1.4);
                            t.setVelocity(t.getLocation().toVector().subtract(end.toVector()).normalize().multiply(1.25).setY(0.65));
                        }
                    }
                }
        );
        return true;
    }
}
