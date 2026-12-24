package com.vexos.fruits.skill.dough.v1;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RestlessDoughBarrageSkill extends Skill {
    public RestlessDoughBarrageSkill(VexosFruits plugin) {
        super(plugin, "restless_dough_barrage", "<gradient:#fff3d6:#e09f5a><bold>Restless Dough Barrage (V1)</bold></gradient>", FruitType.DOUGH, SkillSlot.V, Material.MAGMA_CREAM, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Tung liên hoàn 10 cú đấm bột dồn dập về phía trước.", "<yellow>Đánh thức (V2) → Dough Fist Fusillade!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int hit = 0;
            @Override
            public void run() {
                if (!player.isOnline() || hit >= 10) {
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                Vector dir = player.getLocation().getDirection().normalize();
                double ox = ThreadLocalRandom.current().nextDouble(-1.2, 1.2);
                double oy = ThreadLocalRandom.current().nextDouble(-0.4, 0.8);
                Location strike = player.getEyeLocation().add(dir.clone().multiply(4.2)).add(ox, oy, ox);
                strike.setDirection(dir);

                plugin.getDisplayVFXManager().spawnTemporaryModel(strike, "vfx_dough_fist_v1", 1.2f, 2.3f, 5, Color.fromRGB(255, 238, 205));
                plugin.getSoundManager().playCustom(strike, Sound.ENTITY_SLIME_ATTACK, 0.9f, 0.9f);
                plugin.getParticleManager().spawnTrail(FruitType.DOUGH, strike);

                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, strike, 3.0)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, false)) {
                        plugin.getStatusEffectManager().stunEntity(t, 0.5);
                        if (hit == 9) t.setVelocity(dir.clone().multiply(1.3).setY(0.45));
                    }
                }
                hit++;
            }
        }, 0L, 3L);
        return true;
    }
}
