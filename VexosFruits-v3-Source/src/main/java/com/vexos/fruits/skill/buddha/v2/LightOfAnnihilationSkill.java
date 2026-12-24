package com.vexos.fruits.skill.buddha.v2;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.*;

public class LightOfAnnihilationSkill extends Skill {
    public LightOfAnnihilationSkill(VexosFruits plugin) {
        super(plugin, "light_of_annihilation", "<gradient:#fff7ad:#ff9900><bold>Light of Annihilation ★</bold></gradient>", FruitType.BUDDHA, SkillSlot.C, Material.NETHER_STAR, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Bắn chùm tia Laser ánh sáng vàng khổng lồ kèm vòng hào quang,", "<gray>xuyên thấu kẻ địch và phát nổ siêu tân tinh tại điểm va chạm!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location start = player.getEyeLocation().clone();
        Vector dir = start.getDirection().normalize();
        var hit = player.getWorld().rayTraceBlocks(start, dir, getRange());
        double dist = hit != null ? start.distance(hit.getHitPosition().toLocation(player.getWorld())) : getRange();
        Location end = start.clone().add(dir.clone().multiply(dist));

        plugin.getSoundManager().playCast(FruitType.BUDDHA, start);
        plugin.getSoundManager().playExplosion(FruitType.BUDDHA, end);

        Set<UUID> hits = new HashSet<>();
        for (double d = 1.8; d <= dist; d += 2.2) {
            Location pt = start.clone().add(dir.clone().multiply(d));
            pt.setDirection(dir);
            plugin.getDisplayVFXManager().spawnTemporaryModel(pt, "vfx_buddha_beam", 2.8f, 0.25f, 18, Color.fromRGB(255, 230, 70));
            plugin.getParticleManager().spawnTrail(FruitType.BUDDHA, pt);
            for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, pt, 2.8)) {
                if (hits.add(t.getUniqueId())) plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, true);
            }
        }
        plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, end, 7.0);
        plugin.getDisplayVFXManager().spawnTemporaryModel(end, "vfx_buddha_dome", 1.8f, 7.5f, 18, Color.fromRGB(255, 220, 40));
        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, end, 7.0)) {
            if (!hits.contains(t.getUniqueId())) plugin.getDamageManager().applySkillDamage(player, t, getDamage() * 0.7, true, true);
        }
        return true;
    }
}
