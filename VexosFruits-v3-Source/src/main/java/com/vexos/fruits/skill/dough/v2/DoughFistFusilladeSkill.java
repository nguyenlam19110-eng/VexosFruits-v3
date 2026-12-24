package com.vexos.fruits.skill.dough.v2;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DoughFistFusilladeSkill extends Skill {
    public DoughFistFusilladeSkill(VexosFruits plugin) {
        super(plugin, "dough_fist_fusillade", "<gradient:#ffcf71:#ff3300><bold>Dough Fist Fusillade ★</bold></gradient>", FruitType.DOUGH, SkillSlot.V, Material.MAGMA_CREAM, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "<gold>[V2 AWAKENED] <gray>Mở 6 cổng Donut khổng lồ trên không triệu hồi cơn mưa",
                "<gray>16 nắm đấm Haki đen đỏ giã liên hoàn làm choáng cứng toàn bộ kẻ địch!"
        );
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        var hit = player.rayTraceBlocks(getRange());
        Location center = hit != null ? hit.getHitPosition().toLocation(player.getWorld())
                : player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(9.5));
        int fists = Math.max(8, plugin.getConfig().getInt("skills.dough_fist_fusillade.fists", 16));
        plugin.getSoundManager().playCast(FruitType.DOUGH, center);

        List<ItemDisplay> portals = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            double ang = i * (Math.PI / 3.0);
            Location pLoc = center.clone().add(Math.cos(ang) * 4.2, 3.6, Math.sin(ang) * 4.2);
            pLoc.setDirection(center.toVector().subtract(pLoc.toVector()));
            portals.add(plugin.getDisplayVFXManager().spawnModel(pLoc, "vfx_dough_donut", 2.9f, Color.fromRGB(255, 160, 60)));
        }

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int count = 0;
            @Override
            public void run() {
                if (!player.isOnline() || count >= fists) {
                    portals.forEach(plugin.getDisplayVFXManager()::remove);
                    plugin.getSoundManager().playExplosion(FruitType.DOUGH, center);
                    plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, center, 6.8);
                    plugin.getDisplayVFXManager().spawnExpandingRing(center, "vfx_buddha_ring", 1.5f, 8.0f, 14, Color.fromRGB(255, 70, 30));
                    plugin.getDisplayVFXManager().spawnFlyingDebris(center, Material.SMOOTH_SANDSTONE, 12, 1.7);
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                double ox = ThreadLocalRandom.current().nextDouble(-3.0, 3.0);
                double oz = ThreadLocalRandom.current().nextDouble(-3.0, 3.0);
                Location strike = center.clone().add(ox, 1.0, oz);
                plugin.getDisplayVFXManager().spawnTemporaryModel(strike, "vfx_dough_fist_haki", 1.6f, 4.0f, 6, Color.fromRGB(230, 40, 30));
                plugin.getSoundManager().playCustom(strike, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.0f, 0.8f);
                plugin.getParticleManager().spawnTrail(FruitType.DOUGH, strike);

                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, center, 5.5)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, false)) {
                        plugin.getStatusEffectManager().stunEntity(t, 1.2);
                    }
                }
                count++;
            }
        }, 0L, 3L);
        return true;
    }
}
