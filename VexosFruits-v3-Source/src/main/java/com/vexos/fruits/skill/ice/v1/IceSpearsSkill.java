package com.vexos.fruits.skill.ice.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class IceSpearsSkill extends Skill {
    public IceSpearsSkill(VexosFruits plugin) {
        super(plugin, "ice_spears", "<gradient:#c4f9ff:#38a5ff><bold>Ice Spears (V1)</bold></gradient>", FruitType.ICE, SkillSlot.Z, Material.PRISMARINE_SHARD, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Phóng 3 ngọn thương băng 3D đóng băng cứng mục tiêu 1.8s!", "<yellow>Đánh thức (V2) → Cold Storm!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.ICE, player.getLocation());
        Vector base = player.getLocation().getDirection().normalize();
        for (double ang : new double[]{-0.12, 0.0, 0.12}) {
            Vector dir = base.clone().rotateAroundY(ang);
            plugin.getProjectileManager().launchModelProjectile(
                    player, FruitType.ICE, "vfx_ice_spear", 2.4f, Color.fromRGB(120, 240, 255),
                    player.getEyeLocation(), dir, 1.75, getRange(), 1.8, false, false,
                    (target, loc) -> {
                        if (plugin.getDamageManager().applySkillDamage(player, target, getDamage(), false, true)) {
                            plugin.getStatusEffectManager().freezeEntity(target, 1.8, player, 2.0);
                        }
                    },
                    end -> plugin.getParticleManager().spawnExplosion(FruitType.ICE, end, 2.5)
            );
        }
        return true;
    }
}
