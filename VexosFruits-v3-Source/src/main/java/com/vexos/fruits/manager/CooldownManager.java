package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import org.bukkit.entity.Player;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CooldownManager {
    private final VexosFruits plugin;
    private final Map<UUID, Map<String, Long>> skillCooldowns = new ConcurrentHashMap<>();
    private final Map<UUID, Long> globalLockouts = new ConcurrentHashMap<>();

    public CooldownManager(VexosFruits plugin) { this.plugin = plugin; }
    public boolean isGloballyLocked(Player p) { return System.currentTimeMillis() < globalLockouts.getOrDefault(p.getUniqueId(), 0L); }
    public void applyGlobalLockout(Player p) { globalLockouts.put(p.getUniqueId(), System.currentTimeMillis() + Math.max(50L, plugin.getConfig().getLong("settings.global-skill-lockout-ms", 200L))); }
    public boolean isOnCooldown(Player p, String id) { return getRemainingMillis(p, id) > 0L; }

    public long getRemainingMillis(Player p, String id) {
        var map = skillCooldowns.get(p.getUniqueId());
        if (map == null) return 0L;
        long rem = map.getOrDefault(id, 0L) - System.currentTimeMillis();
        if (rem <= 0L) { map.remove(id); return 0L; }
        return rem;
    }

    public double getRemainingSeconds(Player p, String id) { return Math.ceil(getRemainingMillis(p, id) / 100.0) / 10.0; }
    public void setCooldown(Player p, String id, double sec) {
        if (sec <= 0) return;
        skillCooldowns.computeIfAbsent(p.getUniqueId(), k -> new ConcurrentHashMap<>()).put(id, System.currentTimeMillis() + (long) (sec * 1000.0));
    }
    public void clearAll(UUID id) { skillCooldowns.remove(id); globalLockouts.remove(id); }
}
