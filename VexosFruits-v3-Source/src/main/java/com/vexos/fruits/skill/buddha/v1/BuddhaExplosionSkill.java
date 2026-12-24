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

import java.util.List;

public class BuddhaExplosionSkill extends Skill {
    public BuddhaExplosionSkill(VexosFruits plugin) {
        super(plugin, "buddha_explosion", "<gradient:#fff7ad:#ffa751><bold>Buddha Explosion (V1)</bold></gradient>", FruitType.BUDDHA, SkillSlot.V, Material.SUNFLOWER, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Giải phóng vụ nổ vòm ánh sáng vàng cực lớn xung quanh bản thân.", "<yellow>Đánh thức (V2) → Twilight of the Gods!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location loc = player.getLocation();
        double r = getRange();
        plugin.getSoundManager().playExplosion(FruitType.BUDDHA, loc);
        plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, loc.clone().add(0, 1.5, 0), r);
        plugin.getDisplayVFXManager().spawnTemporaryModel(loc.clone().add(0, 1.5, 0), "vfx_buddha_dome", 1.5f, 8.0f, 20, Color.fromRGB(255, 220, 40));
        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, r)) {
            if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                t.setVelocity(t.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.5).setY(0.6));
            }
        }
        return true;
    }
}
