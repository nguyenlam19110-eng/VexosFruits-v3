package com.vexos.fruits.skill.dough.v1;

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
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

public class CarvedDoughSkill extends Skill {
    public CarvedDoughSkill(VexosFruits plugin) {
        super(plugin, "carved_dough", "<gradient:#fff3d6:#e09f5a><bold>Carved Dough (V1)</bold></gradient>", FruitType.DOUGH, SkillSlot.C, Material.HONEYCOMB, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Biến thành bánh xe bột xoay tròn húc văng đối thủ phía trước.", "<yellow>Đánh thức (V2) → Piercing Clothesline!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        plugin.getSoundManager().playCast(FruitType.DOUGH, player.getLocation());
        ItemDisplay wheel = plugin.getDisplayVFXManager().spawnModel(player.getLocation().add(0, 1.1, 0), "vfx_dough_wheel_v1", 2.8f, Color.fromRGB(255, 238, 205));
        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= 18) {
                    plugin.getDisplayVFXManager().remove(wheel);
                    plugin.getSoundManager().playExplosion(FruitType.DOUGH, player.getLocation());
                    plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, player.getLocation(), 4.2);
                    if (task[0] != null) task[0].cancel();
                    return;
                }
                Vector fwd = player.getLocation().getDirection().setY(0).normalize().multiply(1.0);
                player.setVelocity(fwd.setY(-0.08));
                Location loc = player.getLocation().add(0, 1.1, 0);
                if (wheel != null && wheel.isValid()) {
                    wheel.teleport(loc);
                    plugin.getDisplayVFXManager().setTransform(wheel, new Vector3f(), new Quaternionf().rotateX(ticks * 0.5f), new Vector3f(2.8f, 2.8f, 2.8f), 2);
                }
                if (ticks % 4 == 0) {
                    for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, 2.8)) {
                        if (plugin.getDamageManager().applySkillDamage(player, t, getDamage() * 0.45, false, false)) {
                            t.setVelocity(fwd.clone().multiply(1.1).setY(0.45));
                        }
                    }
                }
                ticks++;
            }
        }, 0L, 1L);
        return true;
    }
}
