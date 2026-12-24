package com.vexos.fruits.skill.ice.v1;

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

public class IceSurgeSkill extends Skill {
    public IceSurgeSkill(VexosFruits plugin) {
        super(plugin, "ice_surge", "<gradient:#c4f9ff:#38a5ff><bold>Ice Surge (V1)</bold></gradient>", FruitType.ICE, SkillSlot.X, Material.PACKED_ICE, false);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gray>[V1] Phóng sóng gai băng trên mặt đất đóng băng cứng kẻ địch 2.2s!", "<yellow>Đánh thức (V2) → Glacial Surge!");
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
            int i = 1;
            @Override
            public void run() {
                if (!player.isOnline() || i > 7) { if (task[0] != null) task[0].cancel(); return; }
                Location loc = origin.clone().add(dir.clone().multiply(i * 1.9));
                plugin.getDisplayVFXManager().spawnTemporaryModel(loc.clone().add(0, 1.1, 0), "vfx_ice_spike", 0.5f, 2.6f, 22, Color.fromRGB(120, 235, 255));
                plugin.getSoundManager().playCustom(loc, Sound.BLOCK_GLASS_BREAK, 0.8f, 1.2f);
                for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, 2.8)) {
                    if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), false, true)) {
                        plugin.getStatusEffectManager().freezeEntity(t, 2.2, player, 2.0);
                    }
                }
                i++;
            }
        }, 0L, 2L);
        return true;
    }
}
