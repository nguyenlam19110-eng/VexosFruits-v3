package com.vexos.fruits.skill;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import java.util.List;

public abstract class Skill {
    protected final VexosFruits plugin;
    private final String id;
    private final String displayName;
    private final FruitType fruitType;
    private final SkillSlot slot;
    private final Material fallbackMaterial;
    private final boolean awakenedSkill;

    protected Skill(VexosFruits plugin, String id, String displayName, FruitType fruitType, SkillSlot slot, Material fallbackMaterial, boolean awakenedSkill) {
        this.plugin = plugin;
        this.id = id;
        this.displayName = displayName;
        this.fruitType = fruitType;
        this.slot = slot;
        this.fallbackMaterial = fallbackMaterial;
        this.awakenedSkill = awakenedSkill;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public FruitType getFruitType() { return fruitType; }
    public SkillSlot getSlot() { return slot; }
    public Material getFallbackMaterial() { return fallbackMaterial; }
    public boolean isAwakenedSkill() { return awakenedSkill; }
    public NamespacedKey getItemModelKey() { return new NamespacedKey("vexosfruits", "skill_" + id); }

    public double getDamage() { return plugin.getConfig().getDouble("skills." + id + ".damage", 8.0); }
    public double getCooldown() { return plugin.getConfig().getDouble("skills." + id + ".cooldown", 7.0); }
    public double getEnergyCost() { return plugin.getConfig().getDouble("skills." + id + ".energy", 18.0); }
    public double getRange() { return plugin.getConfig().getDouble("skills." + id + ".range", 14.0); }

    public abstract List<String> getDescription();
    public abstract boolean execute(Player player, boolean shiftVariant);
    public void cleanup(Player player) {}
}
