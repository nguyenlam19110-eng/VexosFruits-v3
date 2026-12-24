package com.vexos.fruits.skill.ice.v2;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class ColdStormSkill extends Skill {
    public ColdStormSkill(VexosFruits plugin) {
        super(plugin, "cold_storm", "<gradient:#ffffff:#00b4ff><bold>Cold Storm ★</bold></gradient>", FruitType.ICE, SkillSlot.Z, Material.PRISMARINE_SHARD, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Phóng 3 cơn lốc xoáy băng 3D hút, gây sát thương liên tục", "<gray>và ĐÓNG BĂNG CỨNG kẻ địch trong khối băng 2.0s!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.ICE, player.getLocation());
        Vector base = player.getLocation().getDirection().normalize();
        for (double ang : new double[]{-0.22, 0.0, 0.22}) {
            Vector dir = base.clone().rotateAroundY(ang);
            plugin.getProjectileManager().launchModelProjectile(
                    player, FruitType.ICE, "vfx_ice_tornado", 3.4f, Color.fromRGB(115, 240, 255),
                    player.getLocation().add(0, 1.3, 0), dir, 0.9, getRange(), 2.4, true, true,
                    (target, loc) -> {
                        if (plugin.getDamageManager().applySkillDamage(player, target, getDamage(), true, true)) {
                            plugin.getStatusEffectManager().freezeEntity(target, 2.0, player, 2.5);
                        }
                    },
                    end -> plugin.getParticleManager().spawnExplosion(FruitType.ICE, end, 3.2)
            );
        }
        return true;
    }
}
