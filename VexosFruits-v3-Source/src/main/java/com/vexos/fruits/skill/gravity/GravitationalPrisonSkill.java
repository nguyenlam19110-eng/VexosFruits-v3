package com.vexos.fruits.skill.gravity;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public class GravitationalPrisonSkill extends Skill {
    public GravitationalPrisonSkill(VexosFruits plugin) {
        super(plugin, "gravitational_prison", "<gradient:#d291ff:#4b134f><bold>Gravitational Prison</bold></gradient>", FruitType.GRAVITY, SkillSlot.C, Material.CRYING_OBSIDIAN, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>Giam cầm kẻ địch trong Hố Đen khổng lồ 3D nhấc bổng, nghiền nát", "<gray>rồi đập mạnh xuống mặt đất phát nổ!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        var hit = player.rayTraceBlocks(18.0);
        Location center = hit != null ? hit.getHitPosition().toLocation(player.getWorld()).add(0, 2.5, 0)
                : player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(9.5));
        double r = getRange();
        int dur = (int) (plugin.getConfig().getDouble("skills.gravitational_prison.duration-seconds", 3.5) * 20);

        plugin.getSoundManager().playCast(FruitType.GRAVITY, center);
        ItemDisplay prison = plugin.getDisplayVFXManager().spawnModel(center, "vfx_gravity_blackhole", 6.5f, Color.fromRGB(185, 70, 255));

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= dur) {
                    plugin.getDisplayVFXManager().remove(prison);
                    plugin.getSoundManager().playExplosion(FruitType.GRAVITY, center);
                    plugin.getParticleManager().spawnExplosion(FruitType.GRAVITY, center, r);
                    plugin.getDisplayVFXManager().spawnExpandingRing(center, "vfx_gravity_ring", 1.5f, (float) r * 1.15f, 14, Color.fromRGB(185, 70, 255));
                    plugin.getDisplayVFXManager().spawnFlyingDebris(center, Material.CRYING_OBSIDIAN, 14, 1.9);
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, center, r)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                            t.setVelocity(new Vector(0, -1.5, 0));
                        }
                    }
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                if (prison != null && prison.isValid()) {
                    plugin.getDisplayVFXManager().setTransform(prison, new Vector3f(),
                            new Quaternionf().rotateXYZ(ticks * 0.08f, ticks * 0.14f, 0f), new Vector3f(6.5f, 6.5f, 6.5f), 2);
                }
                plugin.getParticleManager().spawnRing(FruitType.GRAVITY, center.clone().add(0, -1.8, 0), r * 0.7, 24);
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, center, r)) {
                    t.setVelocity(center.toVector().subtract(t.getLocation().toVector()).multiply(0.35));
                    t.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 20, 0));
                    if (ticks % 16 == 0) plugin.getDamageManager().applySkillDamage(player, t, getDamage() * 0.25, false, true);
                }
                ticks += 4;
            }
        }, 0L, 4L);
        return true;
    }
}
