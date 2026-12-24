package com.vexos.fruits.skill.ice.v2;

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
import org.bukkit.util.Vector;

import java.util.List;

public class FrozenDragonSkill extends Skill {
    public FrozenDragonSkill(VexosFruits plugin) {
        super(plugin, "frozen_dragon", "<gradient:#ffffff:#008cff><bold>Frozen Dragon ★</bold></gradient>", FruitType.ICE, SkillSlot.C, Material.BLUE_ICE, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Triệu hồi Rồng Băng 3D khổng lồ gầm vang, bay lên trời", "<gray>rồi lao xuống nổ đóng băng cứng mọi kẻ địch 3.0s!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        var hit = player.rayTraceBlocks(getRange());
        Location targetLoc = hit != null ? hit.getHitPosition().toLocation(player.getWorld())
                : player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(16.0));
        Location startLoc = player.getEyeLocation().clone();
        Location apexLoc = startLoc.toVector().getMidpoint(targetLoc.toVector()).toLocation(startLoc.getWorld()).add(0, 10.5, 0);

        plugin.getSoundManager().playCast(FruitType.ICE, startLoc);
        plugin.getSoundManager().playCustom(startLoc, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.1f, 1.35f);
        ItemDisplay dragon = plugin.getDisplayVFXManager().spawnModel(startLoc, "vfx_ice_dragon", 4.8f, Color.fromRGB(130, 242, 255));

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int step = 0;
            final int total = 18;
            @Override
            public void run() {
                if (!player.isOnline() || step > total) {
                    plugin.getDisplayVFXManager().remove(dragon);
                    plugin.getSoundManager().playExplosion(FruitType.ICE, targetLoc);
                    plugin.getParticleManager().spawnExplosion(FruitType.ICE, targetLoc, 7.0);
                    plugin.getDisplayVFXManager().spawnFlyingDebris(targetLoc, Material.BLUE_ICE, 14, 1.7);
                    for (int i = 0; i < 6; i++) {
                        double a = i * (Math.PI / 3.0);
                        plugin.getDisplayVFXManager().spawnTemporaryModel(targetLoc.clone().add(Math.cos(a) * 2.8, 1.3, Math.sin(a) * 2.8),
                                "vfx_ice_spike", 0.5f, 3.6f, 30, Color.fromRGB(130, 240, 255));
                    }
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, targetLoc, 7.0)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, true)) {
                            plugin.getStatusEffectManager().freezeEntity(t, 3.0, player, 3.5);
                        }
                    }
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                double t = (double) step / total, omt = 1.0 - t;
                Vector p = startLoc.toVector().multiply(omt * omt).add(apexLoc.toVector().multiply(2 * omt * t)).add(targetLoc.toVector().multiply(t * t));
                Location cur = p.toLocation(startLoc.getWorld());
                double nt = Math.min(1.0, (double) (step + 1) / total), onmt = 1.0 - nt;
                Vector np = startLoc.toVector().multiply(onmt * onmt).add(apexLoc.toVector().multiply(2 * onmt * nt)).add(targetLoc.toVector().multiply(nt * nt));
                cur.setDirection(np.subtract(p));
                if (dragon != null && dragon.isValid()) dragon.teleport(cur);
                plugin.getParticleManager().spawnTrail(FruitType.ICE, cur);
                step++;
            }
        }, 0L, 1L);
        return true;
    }
}
