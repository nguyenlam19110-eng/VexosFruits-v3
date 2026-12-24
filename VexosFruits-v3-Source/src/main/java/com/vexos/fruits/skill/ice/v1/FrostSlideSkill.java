package com.vexos.fruits.skill.ice.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;

public class FrostSlideSkill extends Skill {
    public FrostSlideSkill(VexosFruits plugin) {
        super(plugin, "frost_slide", "<gradient:#c4f9ff:#38a5ff><bold>Frost Slide (V1)</bold></gradient>", FruitType.ICE, SkillSlot.F, Material.ICE, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Lướt nhanh trên mặt băng.", "<yellow>Đánh thức (V2) → Ice Skating!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        int ticks = (int) (plugin.getConfig().getDouble("skills.frost_slide.duration-seconds", 3.5) * 20);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, ticks, 2));
        Vector dir = player.getLocation().getDirection().setY(0).normalize().multiply(1.1);
        player.setVelocity(dir.setY(0.2));
        plugin.getSoundManager().playCast(FruitType.ICE, player.getLocation());
        final BukkitTask[] t = new BukkitTask[1];
        t[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int el = 0;
            @Override public void run() {
                if (!player.isOnline() || el >= ticks) { if (t[0] != null) t[0].cancel(); return; }
                plugin.getParticleManager().spawnTrail(FruitType.ICE, player.getLocation());
                el += 4;
            }
        }, 0L, 4L);
        return true;
    }
}
