package com.vexos.fruits.skill.ice.v2;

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

public class AbsoluteZeroSkill extends Skill {
    public AbsoluteZeroSkill(VexosFruits plugin) {
        super(plugin, "absolute_zero", "<gradient:#ffffff:#00b4ff><bold>Absolute Zero ★</bold></gradient>", FruitType.ICE, SkillSlot.V, Material.SNOWBALL, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Độ Không Tuyệt Đối triệu hồi 18 băng sơn khổng lồ,", "<gray>ĐÓNG BĂNG CỨNG mọi đối thủ trong 4.0s rồi vỡ băng gây sát thương!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location center = player.getLocation().clone();
        double radius = getRange();
        double freezeSec = plugin.getConfig().getDouble("skills.absolute_zero.freeze-seconds", 4.0);

        plugin.getSoundManager().playExplosion(FruitType.ICE, center);
        plugin.getParticleManager().spawnExplosion(FruitType.ICE, center.clone().add(0, 1.5, 0), radius);
        plugin.getDisplayVFXManager().spawnExpandingRing(center, "vfx_buddha_ring", 1.5f, (float) radius * 1.15f, 16, Color.fromRGB(130, 245, 255));
        plugin.getDisplayVFXManager().spawnFlyingDebris(center, Material.BLUE_ICE, 16, 1.9);

        for (int i = 0; i < 18; i++) {
            double ang = i * (Math.PI * 2.0 / 18.0);
            double dist = (i % 2 == 0) ? radius * 0.45 : radius * 0.85;
            Location loc = center.clone().add(Math.cos(ang) * dist, 1.6, Math.sin(ang) * dist);
            plugin.getDisplayVFXManager().spawnTemporaryModel(loc, "vfx_ice_spike", 0.5f, (i % 2 == 0) ? 4.6f : 3.6f, (int) (freezeSec * 20), Color.fromRGB(145, 245, 255));
        }
        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, center, radius)) {
            if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, true)) {
                plugin.getStatusEffectManager().freezeEntity(t, freezeSec, player, 4.5);
            }
        }
        return true;
    }
}
