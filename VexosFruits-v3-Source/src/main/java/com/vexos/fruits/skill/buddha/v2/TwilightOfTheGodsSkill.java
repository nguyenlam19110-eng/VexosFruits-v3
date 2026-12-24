package com.vexos.fruits.skill.buddha.v2;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;

public class TwilightOfTheGodsSkill extends Skill {
    public TwilightOfTheGodsSkill(VexosFruits plugin) {
        super(plugin, "twilight_of_the_gods", "<gradient:#fff7ad:#ff7700><bold>Twilight of the Gods ★</bold></gradient>", FruitType.BUDDHA, SkillSlot.V, Material.SUNFLOWER, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Vòm ánh sáng thần thánh khổng lồ + 8 cột sáng & sét giáng", "<gray>hủy diệt toàn bộ chiến trường!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location center = player.getLocation().clone();
        double r = getRange();
        plugin.getSoundManager().playExplosion(FruitType.BUDDHA, center);
        plugin.getDisplayVFXManager().spawnTemporaryModel(center.clone().add(0, 2.2, 0), "vfx_buddha_dome", 2.2f, 11.0f, 36, Color.fromRGB(255, 220, 40));
        plugin.getDisplayVFXManager().spawnExpandingRing(center, "vfx_buddha_ring", 2.0f, (float) r * 1.15f, 28, Color.fromRGB(255, 220, 40));

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int wave = 0;
            @Override
            public void run() {
                if (!player.isOnline() || wave >= 4) { if (task[0] != null) task[0].cancel(); return; }
                for (int i = 0; i < 2; i++) {
                    double ang = (wave * 2 + i) * (Math.PI / 4.0);
                    Location pLoc = center.clone().add(Math.cos(ang) * (r * 0.65), 0, Math.sin(ang) * (r * 0.65));
                    pLoc.getWorld().strikeLightningEffect(pLoc);
                    for (int y = 1; y <= 13; y += 3) {
                        plugin.getDisplayVFXManager().spawnTemporaryModel(pLoc.clone().add(0, y, 0), "vfx_buddha_beam", 3.0f, 3.4f, 24, Color.fromRGB(255, 225, 60));
                    }
                    plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, pLoc, 4.5);
                }
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, center, r)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage() * 0.4, true, true)) {
                        t.setVelocity(new Vector(0, 0.5, 0));
                    }
                }
                wave++;
            }
        }, 0L, 6L);
        return true;
    }
}
