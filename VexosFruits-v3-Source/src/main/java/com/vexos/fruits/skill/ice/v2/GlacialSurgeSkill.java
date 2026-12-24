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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.List;

public class GlacialSurgeSkill extends Skill {
    public GlacialSurgeSkill(VexosFruits plugin) {
        super(plugin, "glacial_surge", "<gradient:#ffffff:#00b4ff><bold>Glacial Surge ★</bold></gradient>", FruitType.ICE, SkillSlot.X, Material.PACKED_ICE, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Triệu hồi bức tường 10 băng sơn 3D dâng cao dần,", "<gray>đóng băng cứng mục tiêu trong lồng băng 2.5s!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        Location origin = player.getLocation().clone();
        Vector fwd = player.getLocation().getDirection().setY(0).normalize();
        if (fwd.lengthSquared() < 0.01) fwd = new Vector(1, 0, 0);
        final Vector dir = fwd;
        plugin.getSoundManager().playCast(FruitType.ICE, origin);

        final BukkitTask[] task = new BukkitTask[1];
        task[0] = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int step = 1;
            @Override
            public void run() {
                if (!player.isOnline() || step > 10) { if (task[0] != null) task[0].cancel(); return; }
                Location loc = origin.clone().add(dir.clone().multiply(step * 2.0));
                float scale = 2.5f + step * 0.32f;
                plugin.getDisplayVFXManager().spawnTemporaryModel(loc.clone().add(0, scale * 0.42, 0), "vfx_ice_spike", 0.5f, scale, 28, Color.fromRGB(115, 240, 255));
                plugin.getSoundManager().playCustom(loc, Sound.BLOCK_GLASS_BREAK, 0.9f, 1.05f);
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, 3.4)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), true, true)) {
                        plugin.getStatusEffectManager().freezeEntity(t, 2.5, player, 3.0);
                    }
                }
                step++;
            }
        }, 0L, 2L);
        return true;
    }
}
