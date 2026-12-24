package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.fruit.Fruit;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class GUIManager implements Listener {
    private final VexosFruits plugin;
    private final NamespacedKey actionKey;
    private final NamespacedKey fruitKey;

    public GUIManager(VexosFruits plugin) {
        this.plugin = plugin;
        this.actionKey = new NamespacedKey(plugin, "gui_action");
        this.fruitKey = new NamespacedKey(plugin, "gui_fruit");
    }

    public void openMainMenu(Player player) {
        FruitMenuHolder holder = new FruitMenuHolder();
        Inventory inv = Bukkit.createInventory(holder, 27,
                plugin.parseMiniMessage("<gradient:#ff9a00:#ff3d00><bold>VEXOS FRUITS v3</bold></gradient> <dark_gray>- Chọn Trái"));
        holder.setInventory(inv);
        fillBorder(inv);

        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        int[] slots = {10, 12, 14, 16};
        FruitType[] types = FruitType.values();
        for (int i = 0; i < types.length && i < slots.length; i++) inv.setItem(slots[i], createFruitIcon(types[i], data));

        if (data.getEquippedFruit() != null) {
            inv.setItem(22, createButton(Material.BARRIER, "<red><bold>Tháo Trái Cây Đang Dùng</bold></red>",
                    List.of("<gray>Dọn sạch Hotbar 1-5 & hủy trạng thái."), "unequip", null));
        }
        player.openInventory(inv);
    }

    public void openFruitDetailMenu(Player player, FruitType type) {
        FruitMenuHolder holder = new FruitMenuHolder();
        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        boolean v2 = data.isUsingAwakened(type);
        Inventory inv = Bukkit.createInventory(holder, 36,
                plugin.parseMiniMessage(type.getDisplayName() + (v2 ? " <gold>[V2 AWAKENED]" : " <gray>[V1]")));
        holder.setInventory(inv);
        fillBorder(inv);

        inv.setItem(4, createFruitIcon(type, data));

        Optional<Fruit> fruitOpt = plugin.getFruitManager().getFruit(type);
        if (fruitOpt.isPresent()) {
            int[] skillSlots = {11, 12, 13, 14, 15};
            SkillSlot[] ordered = SkillSlot.values();
            for (int i = 0; i < ordered.length; i++) {
                final int invSlot = skillSlots[i];
                fruitOpt.get().getSkill(ordered[i], v2).ifPresent(skill -> inv.setItem(invSlot, createSkillInfoItem(player, skill)));
            }
        }

        boolean owned = data.hasFruit(type);
        boolean equipped = data.getEquippedFruit() == type;
        if (owned) {
            if (equipped) {
                inv.setItem(31, createButton(Material.RED_CONCRETE, "<red><bold>Tháo Trái Cây</bold></red>",
                        List.of("<gray>Tháo " + type.getPlainName()), "unequip", type.getId()));
            } else {
                inv.setItem(31, createButton(Material.LIME_CONCRETE, "<green><bold>Trang Bị Trái Cây</bold></green>",
                        List.of("<gray>Nạp 5 kỹ năng " + (v2 ? "V2 Awakened" : "V1") + " vào Hotbar 1-5."), "equip", type.getId()));
            }
        } else {
            inv.setItem(31, createButton(Material.GRAY_DYE, "<gray><bold>Chưa Sở Hữu</bold></gray>",
                    List.of("<red>Bạn chưa sở hữu trái này."), "none", type.getId()));
        }

        // V1 / V2 Toggle Button when Awakened is unlocked!
        if (type.isAwakenable() && data.hasAwakenedUnlocked(type)) {
            inv.setItem(33, createButton(v2 ? Material.NETHER_STAR : Material.ECHO_SHARD,
                    v2 ? "<gold><bold>Chế Độ: V2 AWAKENED ★</bold></gold>" : "<aqua><bold>Chế Độ: V1 (Chưa Thức Tỉnh)</bold></aqua>",
                    List.of("<gray>Nhấn để chuyển đổi qua lại giữa bộ chiêu <white>V1</white> và <gold>V2 Awakened</gold>!"),
                    "toggle_v2", type.getId()));
        }

        inv.setItem(27, createButton(Material.ARROW, "<yellow>« Quay Lại</yellow>", List.of("<gray>Về danh sách trái cây"), "back", null));
        player.openInventory(inv);
    }

    private ItemStack createFruitIcon(FruitType type, PlayerFruitData data) {
        ItemStack item = new ItemStack(Material.APPLE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.parseMiniMessage(type.getDisplayName()));
        meta.setItemModel(new NamespacedKey("vexosfruits", type.getItemModelKey()));
        List<Component> lore = new ArrayList<>();
        lore.add(plugin.parseMiniMessage("<gray>Sở hữu: " + (data.hasFruit(type) ? "<green>Đã sở hữu" : "<red>Chưa có")));
        if (type.isAwakenable()) {
            lore.add(plugin.parseMiniMessage("<gray>Dạng đang chọn: " + (data.isUsingAwakened(type) ? "<gold>★ V2 AWAKENED" : (data.hasAwakenedUnlocked(type) ? "<aqua>V1 (Đã mở V2)" : "<white>V1 (Chưa thức tỉnh)"))));
        }
        lore.add(plugin.parseMiniMessage("<gray>Trạng thái: " + (data.getEquippedFruit() == type ? "<aqua>Đang trang bị" : "<gray>Chưa trang bị")));
        lore.add(Component.empty());
        lore.add(plugin.parseMiniMessage("<yellow>▸ Nhấn để xem bộ chiêu V1 / V2 & trang bị"));
        meta.lore(lore);
        meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, "detail");
        meta.getPersistentDataContainer().set(fruitKey, PersistentDataType.STRING, type.getId());
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createSkillInfoItem(Player player, Skill skill) {
        ItemStack item = new ItemStack(skill.getFallbackMaterial());
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.parseMiniMessage("<dark_gray>[" + skill.getSlot().getKeyLabel() + "]</dark_gray> " + skill.getDisplayName()));
        meta.setItemModel(skill.getItemModelKey());
        List<Component> lore = new ArrayList<>();
        for (String line : skill.getDescription()) lore.add(plugin.parseMiniMessage(line));
        lore.add(Component.empty());
        lore.add(plugin.parseMiniMessage("<gray>Sát thương: <red>" + skill.getDamage() + "</red> | Hồi: <yellow>" + skill.getCooldown() + "s</yellow> | <aqua>" + skill.getEnergyCost() + " EN"));
        double rem = plugin.getCooldownManager().getRemainingSeconds(player, skill.getId());
        lore.add(rem > 0 ? plugin.parseMiniMessage("<red>Đang hồi: <white>" + rem + "s") : plugin.parseMiniMessage("<green>✔ Sẵn sàng"));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createButton(Material mat, String name, List<String> lines, String action, String fruitId) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(plugin.parseMiniMessage(name));
        List<Component> lore = new ArrayList<>();
        for (String l : lines) lore.add(plugin.parseMiniMessage(l));
        meta.lore(lore);
        meta.getPersistentDataContainer().set(actionKey, PersistentDataType.STRING, action);
        if (fruitId != null) meta.getPersistentDataContainer().set(fruitKey, PersistentDataType.STRING, fruitId);
        item.setItemMeta(meta);
        return item;
    }

    private void fillBorder(Inventory inv) {
        ItemStack glass = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        meta.displayName(Component.empty());
        glass.setItemMeta(meta);
        for (int i = 0; i < inv.getSize(); i++) if (inv.getItem(i) == null) inv.setItem(i, glass);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof FruitMenuHolder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        var pdc = clicked.getItemMeta().getPersistentDataContainer();
        String action = pdc.get(actionKey, PersistentDataType.STRING);
        if (action == null) return;
        String fruitId = pdc.get(fruitKey, PersistentDataType.STRING);

        switch (action) {
            case "detail" -> FruitType.fromId(fruitId).ifPresent(t -> openFruitDetailMenu(player, t));
            case "back" -> openMainMenu(player);
            case "equip" -> FruitType.fromId(fruitId).ifPresent(t -> {
                plugin.getFruitManager().equipFruit(player, t);
                player.sendMessage(plugin.parseMiniMessage("<green>Đã trang bị " + t.getDisplayName() + "<green>! (Chuột trái: M1 Combo | Chuột phải: Skill)"));
                openFruitDetailMenu(player, t);
            });
            case "unequip" -> {
                plugin.getFruitManager().unequipFruit(player);
                player.sendMessage(plugin.parseMiniMessage("<yellow>Đã tháo trái cây."));
                openMainMenu(player);
            }
            case "toggle_v2" -> FruitType.fromId(fruitId).ifPresent(t -> {
                PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
                boolean nowV2 = data.toggleAwakenedMode(t);
                if (data.getEquippedFruit() == t) plugin.getFruitManager().equipFruit(player, t);
                player.sendMessage(plugin.parseMiniMessage(nowV2 ? "<gold>★ Đã chuyển sang bộ chiêu V2 AWAKENED!" : "<aqua>Đã chuyển về bộ chiêu V1 (Unawakened)!"));
                openFruitDetailMenu(player, t);
            });
            default -> {}
        }
    }

    private static class FruitMenuHolder implements InventoryHolder {
        private Inventory inventory;
        public void setInventory(Inventory inv) { this.inventory = inv; }
        @Override public Inventory getInventory() { return inventory; }
    }
}
