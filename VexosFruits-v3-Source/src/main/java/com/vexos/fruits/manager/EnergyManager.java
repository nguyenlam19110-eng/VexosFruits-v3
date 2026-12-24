package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EnergyManager implements Listener {
    private final VexosFruits plugin;
    private final Map<UUID, Double> energyMap = new ConcurrentHashMap<>();
    private final MiniMessage mm = MiniMessage.miniMessage();
    private double maxEnergy;
    private BukkitTask regenTask;

    public EnergyManager(VexosFruits plugin) { this.plugin = plugin; reload(); }

    public void reload() {
        if (regenTask != null) regenTask.cancel();
        this.maxEnergy = Math.max(10.0, plugin.getConfig().getDouble("energy.max-energy", 100.0));
        double regen = Math.max(0.5, plugin.getConfig().getDouble("energy.regen-per-second", 9.0));
        long interval = Math.max(1L, plugin.getConfig().getLong("energy.tick-interval", 4L));
        double step = regen * (interval / 20.0);
        this.regenTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                double cur = getEnergy(p);
                if (cur < maxEnergy) energyMap.put(p.getUniqueId(), Math.min(maxEnergy, cur + step));
            }
        }, interval, interval);
    }

    public double getMaxEnergy() { return maxEnergy; }
    public double getEnergy(Player p) { return energyMap.computeIfAbsent(p.getUniqueId(), id -> maxEnergy); }
    public boolean hasEnergy(Player p, double amt) { return getEnergy(p) >= amt; }
    public boolean consumeEnergy(Player p, double amt) {
        double cur = getEnergy(p);
        if (cur < amt) return false;
        energyMap.put(p.getUniqueId(), Math.max(0.0, cur - amt));
        return true;
    }

    public Component buildActionBarStatus(Player p, String label) {
        double cur = getEnergy(p);
        int filled = (int) Math.round((cur / maxEnergy) * 10.0);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) bar.append(i < filled ? "<aqua>■</aqua>" : "<dark_gray>■</dark_gray>");
        return mm.deserialize(String.format("<aqua><bold>EN</bold></aqua> %s <white>%.0f/%.0f</white> <dark_gray>|</dark_gray> %s", bar, cur, maxEnergy, label));
    }

    public void shutdown() { if (regenTask != null) regenTask.cancel(); energyMap.clear(); }
    @EventHandler public void onJoin(PlayerJoinEvent e) { energyMap.put(e.getPlayer().getUniqueId(), maxEnergy); }
    @EventHandler public void onQuit(PlayerQuitEvent e) { energyMap.remove(e.getPlayer().getUniqueId()); }
}
