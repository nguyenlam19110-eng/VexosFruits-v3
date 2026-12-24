package com.vexos.fruits.skill.ice.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.List;

public class IceBirdSkill extends Skill {
    public IceBirdSkill(VexosFruits plugin) {
        super(plugin, "ice_bird", "<gradient:#c4f9ff:#38a5ff><bold>Ice Bird (V1)</bold></gradient>", FruitType.ICE, SkillSlot.C, Material.BLUE_ICE, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Phóng Chim Băng 3D lao thẳng về phía trước nổ đóng băng 2.5s!", "<yellow>Đánh thức (V2) → Frozen Dragon!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.ICE, player.getLocation());
        plugin.getProjectileManager().launchModelProjectile(
                player, FruitType.ICE, "vfx_ice_bird", 3.4f, Color.fromRGB(140, 245, 255),
                player.getEyeLocation(), player.getLocation().getDirection(), 1.35, getRange(), 2.3, false, false,
                null,
                end -> {
                    plugin.getSoundManager().playExplosion(FruitType.ICE, end);
                    plugin.getParticleManager().spawnExplosion(FruitType.ICE, end, 5.2);
                    plugin.getDisplayVFXManager().spawnFlyingDebris(end, Material.BLUE_ICE, 8, 1.4);
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, end, 5.2)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                            plugin.getStatusEffectManager().freezeEntity(t, 2.5, player, 2.5);
                        }
                    }
                }
        );
        return true;
    }
}
