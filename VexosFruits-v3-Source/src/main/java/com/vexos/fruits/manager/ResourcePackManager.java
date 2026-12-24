package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.net.URI;
import java.util.UUID;

public class ResourcePackManager implements Listener {
    private final VexosFruits plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();
    private boolean enabled, required;
    private String url, sha1;
    private Component prompt;

    public ResourcePackManager(VexosFruits plugin) { this.plugin = plugin; reload(); }

    public void reload() {
        enabled = plugin.getConfig().getBoolean("resource-pack.enabled", false);
        required = plugin.getConfig().getBoolean("resource-pack.required", false);
        url = plugin.getConfig().getString("resource-pack.url", "").trim();
        sha1 = plugin.getConfig().getString("resource-pack.sha1", "").trim();
        prompt = mm.deserialize(plugin.getConfig().getString("resource-pack.prompt", "<gold>VexosFruits Resource Pack</gold>"));
    }

    public void sendPack(Player p) {
        if (!enabled || url.isBlank()) return;
        try {
            var b = ResourcePackInfo.resourcePackInfo().id(UUID.nameUUIDFromBytes(url.getBytes())).uri(URI.create(url));
            if (sha1.length() == 40) b.hash(sha1);
            p.sendResourcePacks(ResourcePackRequest.resourcePackRequest().packs(b.build()).prompt(prompt).required(required).build());
        } catch (IllegalArgumentException ex) { plugin.getLogger().warning("Invalid resource-pack URL: " + url); }
    }

    @EventHandler public void onJoin(PlayerJoinEvent e) { sendPack(e.getPlayer()); }
}
