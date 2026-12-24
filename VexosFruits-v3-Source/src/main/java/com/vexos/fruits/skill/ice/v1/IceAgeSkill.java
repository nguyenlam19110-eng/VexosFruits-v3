package com.vexos.fruits.skill.ice.v1;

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

public class IceAgeSkill extends Skill {
    public IceAgeSkill(VexosFruits plugin) {
        super(plugin, "ice_age", "<gradient:#ffffff:#38a5ff><bold>Ice Age (V1)</bold></gradient>", FruitType.ICE, SkillSlot.V, Material.SNOWBALL, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Kỷ Băng Hà đóng băng cứng mọi đối thủ xung quanh trong khối băng 3D 3.5s!", "<yellow>Đánh thức (V2) → Absolute Zero!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location center = player.getLocation().clone();
        double radius = getRange();
        double freezeSec = plugin.getConfig().getDouble("skills.ice_age.freeze-seconds", 3.5);

        plugin.getSoundManager().playExplosion(FruitType.ICE, center);
        plugin.getParticleManager().spawnExplosion(FruitType.ICE, center.clone().add(0, 1.2, 0), radius);
        plugin.getParticleManager().spawnRing(FruitType.ICE, center, radius, 36);
        plugin.getDisplayVFXManager().spawnFlyingDebris(center, Material.BLUE_ICE, 10, 1.5);

        for (int i = 0; i < 10; i++) {
            double ang = i * (Math.PI * 2.0 / 10.0);
            Location loc = center.clone().add(Math.cos(ang) * radius * 0.65, 1.2, Math.sin(ang) * radius * 0.65);
            plugin.getDisplayVFXManager().spawnTemporaryModel(loc, "vfx_ice_spike", 0.5f, 3.2f, (int) (freezeSec * 20), Color.fromRGB(130, 240, 255));
        }
        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, center, radius)) {
            if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                plugin.getStatusEffectManager().freezeEntity(t, freezeSec, player, 3.0);
            }
        }
        return true;
    }
}
