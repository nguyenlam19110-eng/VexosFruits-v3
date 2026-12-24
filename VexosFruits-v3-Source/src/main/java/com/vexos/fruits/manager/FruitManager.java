package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.fruit.*;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class FruitManager {
    private final VexosFruits plugin;
    private final Map<FruitType, Fruit> fruits = new EnumMap<>(FruitType.class);
    private final NamespacedKey skillItemKey;
    private final NamespacedKey physicalFruitKey;

    public FruitManager(VexosFruits plugin) {
        this.plugin = plugin;
        this.skillItemKey = new NamespacedKey(plugin, "skill_id");
        this.physicalFruitKey = new NamespacedKey(plugin, "physical_fruit_id");
        fruits.put(FruitType.DOUGH, new DoughFruit(plugin));
        fruits.put(FruitType.ICE, new IceFruit(plugin));
        fruits.put(FruitType.BUDDHA, new BuddhaFruit(plugin));
        fruits.put(FruitType.GRAVITY, new GravityFruit(plugin));
    }

    public Optional<Fruit> getFruit(FruitType type) { return Optional.ofNullable(fruits.get(type)); }
    public Collection<Fruit> getAllFruits() { return Collections.unmodifiableCollection(fruits.values()); }

    public boolean isSkillItem(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(skillItemKey, PersistentDataType.STRING);
    }

    public Optional<FruitType> getPhysicalFruitType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return Optional.empty();
        return FruitType.fromId(item.getItemMeta().getPersistentDataContainer().get(physicalFruitKey, PersistentDataType.STRING));
    }

    public ItemStack createPhysicalFruitItem(FruitType type) {
        ItemStack item = new ItemStack(Material.APPLE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.parseMiniMessage(type.getDisplayName() + " <gray>(Trái Ác Quỷ 3D)"));
        meta.lore(List.of(
                plugin.parseMiniMessage("<gray>Trái Ác Quỷ 3D thuộc <gold>VexosFruits v3</gold>."),
                plugin.parseMiniMessage("<yellow>▸ Chuột phải để ĂN và nạp toàn bộ kỹ năng + M1!")
        ));
        meta.setItemModel(new NamespacedKey("vexosfruits", type.getItemModelKey()));
        meta.getPersistentDataContainer().set(physicalFruitKey, PersistentDataType.STRING, type.getId());
        item.setItemMeta(meta);
        return item;
    }

    public void equipFruit(Player player, FruitType type) {
        unequipFruit(player);
        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        data.addFruit(type);
        data.setEquippedFruit(type);

        Fruit fruit = fruits.get(type);
        if (fruit != null) {
            boolean v2 = data.isUsingAwakened(type);
            for (SkillSlot slot : SkillSlot.values()) {
                fruit.getSkill(slot, v2).ifPresent(skill -> player.getInventory().setItem(slot.getHotbarIndex(), createSkillItem(skill)));
            }
        }
        plugin.getPlayerDataManager().saveData(player.getUniqueId());
    }

    public void unequipFruit(Player player) {
        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        FruitType current = data.getEquippedFruit();
        if (current != null) getFruit(current).ifPresent(f -> f.getAllSkills().forEach(s -> s.cleanup(player)));
        for (int i = 0; i < 9; i++) {
            if (isSkillItem(player.getInventory().getItem(i))) player.getInventory().setItem(i, null);
        }
        data.setEquippedFruit(null);
        plugin.getPlayerDataManager().saveData(player.getUniqueId());
    }

    public ItemStack createSkillItem(Skill skill) {
        ItemStack item = new ItemStack(skill.getFallbackMaterial());
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.parseMiniMessage("<dark_gray>[" + skill.getSlot().getKeyLabel() + "]</dark_gray> " + skill.getDisplayName()));
        List<Component> lore = new ArrayList<>();
        for (String line : skill.getDescription()) lore.add(plugin.parseMiniMessage(line));
        lore.add(Component.empty());
        lore.add(plugin.parseMiniMessage("<gray>Chuột trái: <white>Đánh thường (M1 Combo)</white> | Chuột phải: <yellow>Tung chiêu"));
        lore.add(plugin.parseMiniMessage("<gray>Sát thương: <red>" + skill.getDamage() + "</red> | Hồi chiêu: <yellow>" + skill.getCooldown() + "s</yellow> | <aqua>" + skill.getEnergyCost() + " EN"));
        meta.lore(lore);
        meta.setItemModel(skill.getItemModelKey());
        meta.getPersistentDataContainer().set(skillItemKey, PersistentDataType.STRING, skill.getId());
        item.setItemMeta(meta);
        return item;
    }

    public void cleanupPlayer(Player player) {
        for (Fruit f : fruits.values()) f.getAllSkills().forEach(s -> s.cleanup(player));
        plugin.getM1ComboManager().cleanup(player.getUniqueId());
    }
}
