package com.vexos.fruits.skill.buddha.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class GoldenDashSkill extends Skill {
    public GoldenDashSkill(VexosFruits plugin) {
        super(plugin, "golden_dash", "<gradient:#ffe259:#ffa751><bold>Golden Dash (V1)</bold></gradient>", FruitType.BUDDHA, SkillSlot.F, Material.FEATHER, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Lướt nhanh ánh sáng vàng về phía trước.", "<yellow>Đánh thức (V2) → Retribution Dash (Tóm & đập nát đối thủ)!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Vector dir = player.getLocation().getDirection().setY(0).normalize().multiply(1.4).setY(0.2);
        player.setVelocity(dir);
        plugin.getSoundManager().playCast(FruitType.BUDDHA, player.getLocation());
        plugin.getParticleManager().spawnRing(FruitType.BUDDHA, player.getLocation(), 2.5, 16);
        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, player.getLocation(), 3.2)) {
            plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, false);
        }
        return true;
    }
}
