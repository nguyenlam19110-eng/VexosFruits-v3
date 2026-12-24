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
import org.bukkit.util.Vector;

import java.util.List;

public class PastryRiverSkill extends Skill {
    public PastryRiverSkill(VexosFruits plugin) {
        super(plugin, "pastry_river", "<gradient:#fff3d6:#ff7b00><bold>Pastry River ★</bold></gradient>", FruitType.DOUGH, SkillSlot.X, Material.CLAY_BALL, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of(
                "<gold>[V2 AWAKENED] <gray>Mặt đất: 10 gai bột sắc nhọn trồi lên hất tung kẻ địch.",
                "<yellow>Shift + Chuột phải (Không trung): <white>Trói địch qua 3 vòng Donut",
                "<white>rồi giáng cú đấm Haki khổng lồ đập thẳng xuống mặt đất!"
        );
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        return shiftVariant ? executeAir(player) : executeGround(player);
    }

    private boolean executeGround(Player player) {
        Location origin = player.getLocation().clone();
        Vector fwd = player.getLocation().getDirection().setY(0).normalize();
        if (fwd.lengthSquared() < 0.01) fwd = new Vector(1, 0, 0);
        final Vector dir = fwd;

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int i = 1;
            @Override
            public void run() {
                if (!player.isOnline() || i > 10) { if (task[0] != null) task[0].cancel(); return; }
                Location loc = origin.clone().add(dir.clone().multiply(i * 1.8));
                plugin.getDisplayVFXManager().spawnTemporaryModel(loc.clone().add(0, 1.4, 0), "vfx_dough_spike", 0.5f, 3.6f, 24, Color.fromRGB(255, 225, 180));
                plugin.getParticleManager().spawnTrail(FruitType.DOUGH, loc);
                plugin.getSoundManager().playCustom(loc, Sound.BLOCK_POINTED_DRIPSTONE_LAND, 1.0f, 0.7f);
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, 3.3)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, false)) {
                        t.setVelocity(new Vector(dir.getX() * 0.4, 1.05, dir.getZ() * 0.4));
                        plugin.getStatusEffectManager().stunEntity(t, 1.4);
                    }
                }
                i++;
            }
        }, 0L, 2L);
        return true;
    }

    private boolean executeAir(Player player) {
        Location center = player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(7.5));
        List<LivingEntity> targets = plugin.getDamageManager().getTargetsInRadius(player, center, 4.8);
        Location anchor = targets.isEmpty() ? center : targets.get(0).getLocation().clone();

        for (int r = 0; r < 3; r++) {
            plugin.getDisplayVFXManager().spawnTemporaryModel(anchor.clone().add(0, r * 1.7 + 0.8, 0), "vfx_dough_donut", 2.8f, 3.4f, 24, Color.fromRGB(255, 135, 35));
        }
        for (LivingEntity t : targets) {
            plugin.getStatusEffectManager().stunEntity(t, 1.8);
            t.setVelocity(new Vector(0, 0.9, 0));
            plugin.getDamageManager().applySkillDamage(player, t, getDamage() * 0.4, true, false);
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            ItemDisplay fist = plugin.getDisplayVFXManager().spawnModel(anchor.clone().add(0, 6.5, 0), "vfx_dough_fist_haki", 5.2f, Color.fromRGB(220, 40, 30));
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (fist != null && fist.isValid()) fist.teleport(anchor.clone().add(0, 1.2, 0));
                plugin.getSoundManager().playExplosion(FruitType.DOUGH, anchor);
                plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, anchor, 6.0);
                plugin.getDisplayVFXManager().spawnExpandingRing(anchor, "vfx_buddha_ring", 1.2f, 7.0f, 12, Color.fromRGB(255, 95, 25));
                plugin.getDisplayVFXManager().spawnFlyingDebris(anchor, Material.SMOOTH_SANDSTONE, 12, 1.7);
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, anchor, 6.0)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage() * 0.95, true, false)) {
                        t.setVelocity(new Vector(0, -1.4, 0));
                    }
                }
                Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getDisplayVFXManager().remove(fist), 14L);
            }, 6L);
        }, 11L);
        return true;
    }
}
