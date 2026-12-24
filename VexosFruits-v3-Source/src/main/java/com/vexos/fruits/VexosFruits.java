package com.vexos.fruits;

import com.vexos.fruits.command.CommandManager;
import com.vexos.fruits.listener.CombatListener;
import com.vexos.fruits.manager.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class VexosFruits extends JavaPlugin {
    private static VexosFruits instance;
    private final MiniMessage mm = MiniMessage.miniMessage();

    private PlayerDataManager playerDataManager;
    private CooldownManager cooldownManager;
    private EnergyManager energyManager;
    private DamageManager damageManager;
    private ResourcePackManager resourcePackManager;
    private ParticleManager particleManager;
    private SoundManager soundManager;
    private DisplayVFXManager displayVFXManager;
    private StatusEffectManager statusEffectManager;
    private ProjectileManager projectileManager;
    private M1ComboManager m1ComboManager;
    private FruitManager fruitManager;
    private SkillManager skillManager;
    private GUIManager guiManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.playerDataManager = new PlayerDataManager(this);
        this.cooldownManager = new CooldownManager(this);
        this.energyManager = new EnergyManager(this);
        this.damageManager = new DamageManager(this);
        this.resourcePackManager = new ResourcePackManager(this);
        this.particleManager = new ParticleManager(this);
        this.soundManager = new SoundManager();
        this.displayVFXManager = new DisplayVFXManager(this);
        this.statusEffectManager = new StatusEffectManager(this);
        this.projectileManager = new ProjectileManager(this);
        this.m1ComboManager = new M1ComboManager(this);
        this.fruitManager = new FruitManager(this);
        this.skillManager = new SkillManager(this);
        this.guiManager = new GUIManager(this);

        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(playerDataManager, this);
        pm.registerEvents(energyManager, this);
        pm.registerEvents(resourcePackManager, this);
        pm.registerEvents(statusEffectManager, this);
        pm.registerEvents(guiManager, this);
        pm.registerEvents(new CombatListener(this), this);

        CommandManager cmd = new CommandManager(this);
        PluginCommand fruitCmd = getCommand("fruit");
        if (fruitCmd != null) {
            fruitCmd.setExecutor(cmd);
            fruitCmd.setTabCompleter(cmd);
        }
        getLogger().info("VexosFruits v3.0 (V1 & V2 Awakened + M1 Combos + Real 3D Freeze) enabled!");
    }

    @Override
    public void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) if (fruitManager != null) fruitManager.cleanupPlayer(p);
        if (statusEffectManager != null) statusEffectManager.shutdown();
        if (projectileManager != null) projectileManager.shutdown();
        if (displayVFXManager != null) displayVFXManager.shutdown();
        if (energyManager != null) energyManager.shutdown();
        if (playerDataManager != null) playerDataManager.shutdown();
    }

    public void reloadPlugin() {
        for (Player p : Bukkit.getOnlinePlayers()) if (fruitManager != null) fruitManager.cleanupPlayer(p);
        reloadConfig();
        if (energyManager != null) energyManager.reload();
        if (resourcePackManager != null) resourcePackManager.reload();
    }

    public Component formatMessage(String path, String fallback) {
        String prefix = getConfig().getString("messages.prefix", "<gold>VexosFruits » </gold>");
        return mm.deserialize(prefix + getConfig().getString(path, fallback));
    }

    public Component parseMiniMessage(String text) { return mm.deserialize(text); }
    public static VexosFruits getInstance() { return instance; }

    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public EnergyManager getEnergyManager() { return energyManager; }
    public DamageManager getDamageManager() { return damageManager; }
    public ResourcePackManager getResourcePackManager() { return resourcePackManager; }
    public ParticleManager getParticleManager() { return particleManager; }
    public SoundManager getSoundManager() { return soundManager; }
    public DisplayVFXManager getDisplayVFXManager() { return displayVFXManager; }
    public StatusEffectManager getStatusEffectManager() { return statusEffectManager; }
    public ProjectileManager getProjectileManager() { return projectileManager; }
    public M1ComboManager getM1ComboManager() { return m1ComboManager; }
    public FruitManager getFruitManager() { return fruitManager; }
    public SkillManager getSkillManager() { return skillManager; }
    public GUIManager getGuiManager() { return guiManager; }
}
