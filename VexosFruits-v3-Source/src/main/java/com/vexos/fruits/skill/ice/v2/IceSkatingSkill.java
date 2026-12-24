package com.vexos.fruits.skill.ice.v2;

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

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class IceSkatingSkill extends Skill {
    private final Map<UUID, BukkitTask> tasks = new ConcurrentHashMap<>();

    public IceSkatingSkill(VexosFruits plugin) {
        super(plugin, "ice_skating", "<gradient:#ffffff:#00b4ff><bold>Ice Skating ★</bold></gradient>", FruitType.ICE, SkillSlot.F, Material.ICE, true);
    }

    @Override
    public List<String> getDescription() {
        return List.of("<gold>[V2 AWAKENED] <gray>Trượt băng siêu tốc trên đất liền & đại dương đóng băng!");
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        if (tasks.containsKey(player.getUniqueId())) { cleanup(player); return true; }
        int ticks = (int) (plugin.getConfig().getDouble("skills.ice_skating.duration-seconds", 7.0) * 20);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, ticks, 3));
        plugin.getSoundManager().playCast(FruitType.ICE, player.getLocation());

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int el = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || el >= ticks) { cleanup(player); return; }
                Vector dir = player.getLocation().getDirection().setY(0).normalize().multiply(0.95);
                player.setVelocity(new Vector(dir.getX(), player.isOnGround() ? 0.05 : player.getVelocity().getY(), dir.getZ()));
                plugin.getParticleManager().spawnRing(FruitType.ICE, player.getLocation(), 1.2, 10);
                el += 2;
            }
        }, 0L, 2L);
        tasks.put(player.getUniqueId(), task);
        return true;
    }

    @Override
    public void cleanup(Player p) {
        if (p == null) return;
        BukkitTask t = tasks.remove(p.getUniqueId());
        if (t != null) t.cancel();
    }
}
