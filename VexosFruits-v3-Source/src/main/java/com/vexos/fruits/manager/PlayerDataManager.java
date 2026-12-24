package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class PlayerDataManager implements Listener {
    private final VexosFruits plugin;
    private final File dataFolder;
    private final Map<UUID, PlayerFruitData> cache = new ConcurrentHashMap<>();
    private final BukkitTask autoSaveTask;

    public PlayerDataManager(VexosFruits plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists() && !dataFolder.mkdirs()) plugin.getLogger().warning("Could not create playerdata directory!");
        long ticks = Math.max(30L, plugin.getConfig().getLong("settings.auto-save-interval-seconds", 300L)) * 20L;
        this.autoSaveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, this::saveAll, ticks, ticks);
    }

    public PlayerFruitData getData(UUID uuid) { return cache.computeIfAbsent(uuid, this::loadFromFile); }
    public PlayerFruitData getData(Player p) { return getData(p.getUniqueId()); }

    private PlayerFruitData loadFromFile(UUID uuid) {
        PlayerFruitData data = new PlayerFruitData(uuid);
        File file = new File(dataFolder, uuid + ".yml");
        if (!file.exists()) return data;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        for (String id : cfg.getStringList("owned-fruits")) FruitType.fromId(id).ifPresent(data::addFruit);
        for (String id : cfg.getStringList("awakened-fruits")) FruitType.fromId(id).ifPresent(t -> data.setAwakened(t, true));
        String eq = cfg.getString("equipped-fruit");
        if (eq != null && !eq.isBlank()) FruitType.fromId(eq).ifPresent(data::setEquippedFruit);
        return data;
    }

    public synchronized void saveData(UUID uuid) {
        PlayerFruitData data = cache.get(uuid);
        if (data == null) return;
        File file = new File(dataFolder, uuid + ".yml");
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("owned-fruits", data.getOwnedFruits().stream().map(FruitType::getId).toList());
        cfg.set("awakened-fruits", data.getAwakenedFruits().stream().map(FruitType::getId).toList());
        cfg.set("equipped-fruit", data.getEquippedFruit() != null ? data.getEquippedFruit().getId() : "");
        try { cfg.save(file); } catch (IOException ex) { plugin.getLogger().log(Level.SEVERE, "Failed saving " + uuid, ex); }
    }

    public void saveAll() { cache.keySet().forEach(this::saveData); }
    public void shutdown() { autoSaveTask.cancel(); saveAll(); cache.clear(); }

    @EventHandler public void onJoin(PlayerJoinEvent e) { getData(e.getPlayer().getUniqueId()); }
    @EventHandler public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            saveData(id);
            if (Bukkit.getPlayer(id) == null) cache.remove(id);
        });
    }
}
