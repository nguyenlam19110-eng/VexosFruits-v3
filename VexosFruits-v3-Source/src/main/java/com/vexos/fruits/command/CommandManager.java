package com.vexos.fruits.command;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

public class CommandManager implements CommandExecutor, TabCompleter {
    private final VexosFruits plugin;
    public CommandManager(VexosFruits plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("vexosfruits.use")) {
            sender.sendMessage(plugin.formatMessage("messages.no-permission", "<red>Bạn không có quyền."));
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("menu")) {
            if (!(sender instanceof Player p)) { sender.sendMessage(plugin.parseMiniMessage("<red>Chỉ người chơi dùng được.")); return true; }
            plugin.getGuiManager().openMainMenu(p);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "help" -> sendHelp(sender);
            case "list" -> sendList(sender);
            case "give" -> handleGive(sender, args, false);
            case "item" -> handleGive(sender, args, true);
            case "awaken" -> handleAwaken(sender, args, true);
            case "unawaken" -> handleAwaken(sender, args, false);
            case "reload" -> handleReload(sender);
            case "debug" -> handleDebug(sender);
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender s) {
        s.sendMessage(plugin.parseMiniMessage("<gradient:#ff9a00:#ff3d00><bold>━━━ VEXOS FRUITS v3 (V1 & V2 AWAKENED) ━━━</bold></gradient>"));
        s.sendMessage(plugin.parseMiniMessage("<yellow>/fruit menu <gray>- Mở GUI chọn trái, bật/tắt V1↔V2 & xem bộ chiêu"));
        s.sendMessage(plugin.parseMiniMessage("<yellow>/fruit give <player> <fruit> <gray>- Trang bị trái (Mặc định V1, M1 chuột trái)"));
        s.sendMessage(plugin.parseMiniMessage("<yellow>/fruit item <player> <fruit> <gray>- Nhận Trái 3D cầm tay (Chuột phải ăn)"));
        s.sendMessage(plugin.parseMiniMessage("<yellow>/fruit awaken <player> <fruit> <gray>- Mở khóa & chuyển sang bộ chiêu V2 AWAKENED!"));
        s.sendMessage(plugin.parseMiniMessage("<yellow>/fruit unawaken <player> <fruit> <gray>- Đưa trái về dạng V1"));
        s.sendMessage(plugin.parseMiniMessage("<yellow>/fruit reload <gray>- Tải lại config.yml"));
    }

    private void sendList(CommandSender s) {
        s.sendMessage(plugin.parseMiniMessage("<gold><bold>Danh sách Trái Cây VexosFruits v3:</bold></gold>"));
        for (FruitType t : FruitType.values()) {
            s.sendMessage(plugin.parseMiniMessage("<dark_gray>• </dark_gray>" + t.getDisplayName() + (t.isAwakenable() ? " <gold>[V1 + V2 Awakened]" : " <light_purple>[Reworked]") + " <gray>(ID: " + t.getId() + ")"));
        }
    }

    private void handleGive(CommandSender sender, String[] args, boolean physical) {
        if (!sender.hasPermission("vexosfruits.give")) { sender.sendMessage(plugin.formatMessage("messages.no-permission", "<red>Không có quyền.")); return; }
        if (args.length < 3) { sender.sendMessage(plugin.parseMiniMessage("<red>Cách dùng: /fruit " + (physical ? "item" : "give") + " <player> <dough|ice|buddha|gravity>")); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { sender.sendMessage(plugin.parseMiniMessage("<red>Không tìm thấy người chơi.")); return; }
        Optional<FruitType> opt = FruitType.fromId(args[2]);
        if (opt.isEmpty()) { sender.sendMessage(plugin.parseMiniMessage("<red>Trái không hợp lệ.")); return; }

        FruitType type = opt.get();
        if (physical) {
            target.getInventory().addItem(plugin.getFruitManager().createPhysicalFruitItem(type));
            sender.sendMessage(plugin.parseMiniMessage("<green>Đã cấp Trái 3D " + type.getDisplayName() + " <green>cho <white>" + target.getName()));
        } else {
            plugin.getFruitManager().equipFruit(target, type);
            sender.sendMessage(plugin.parseMiniMessage("<green>Đã trang bị " + type.getDisplayName() + " <green>cho <white>" + target.getName()));
            target.sendMessage(plugin.parseMiniMessage("<green>Đã trang bị " + type.getDisplayName() + "<green>! <yellow>Chuột trái: M1 Combo | Chuột phải: Tung chiêu!"));
        }
    }

    private void handleAwaken(CommandSender sender, String[] args, boolean wake) {
        if (!sender.hasPermission("vexosfruits.give")) { sender.sendMessage(plugin.formatMessage("messages.no-permission", "<red>Không có quyền.")); return; }
        if (args.length < 3) { sender.sendMessage(plugin.parseMiniMessage("<red>Cách dùng: /fruit " + (wake ? "awaken" : "unawaken") + " <player> <dough|ice|buddha>")); return; }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { sender.sendMessage(plugin.parseMiniMessage("<red>Không tìm thấy người chơi.")); return; }
        Optional<FruitType> opt = FruitType.fromId(args[2]);
        if (opt.isEmpty() || !opt.get().isAwakenable()) { sender.sendMessage(plugin.parseMiniMessage("<red>Trái này không có dạng Awaken V2.")); return; }

        FruitType type = opt.get();
        PlayerFruitData data = plugin.getPlayerDataManager().getData(target);
        data.setAwakened(type, wake);
        plugin.getPlayerDataManager().saveData(target.getUniqueId());
        plugin.getFruitManager().equipFruit(target, type);

        if (wake) {
            plugin.getParticleManager().spawnExplosion(type, target.getLocation().add(0, 1.0, 0), 5.0);
            plugin.getSoundManager().playExplosion(type, target.getLocation());
            sender.sendMessage(plugin.parseMiniMessage("<gold>★ Đã ĐÁNH THỨC (V2) " + type.getDisplayName() + " <gold>cho <white>" + target.getName()));
            target.sendMessage(plugin.parseMiniMessage("<gold><bold>★ THỨC TỈNH V2 THÀNH CÔNG!</bold></gold> Toàn bộ 5 chiêu & M1 của " + type.getDisplayName() + " <yellow>đã nâng cấp hoàn toàn!"));
        } else {
            sender.sendMessage(plugin.parseMiniMessage("<aqua>Đã đưa " + type.getDisplayName() + " <aqua>của <white>" + target.getName() + " <aqua>về dạng V1."));
        }
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("vexosfruits.reload")) { sender.sendMessage(plugin.formatMessage("messages.no-permission", "<red>Không có quyền.")); return; }
        plugin.reloadPlugin();
        sender.sendMessage(plugin.formatMessage("messages.reload-success", "<green>Đã reload VexosFruits v3!"));
    }

    private void handleDebug(CommandSender sender) {
        if (!sender.hasPermission("vexosfruits.admin")) { sender.sendMessage(plugin.formatMessage("messages.no-permission", "<red>Không có quyền.")); return; }
        sender.sendMessage(plugin.parseMiniMessage("<gold>VexosFruits v3.0 — 4 Fruits, 35 V1+V2 Skills + 4 M1 Combos + Real Freeze System"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("help", "list", "menu"));
            if (sender.hasPermission("vexosfruits.give")) subs.addAll(List.of("give", "item", "awaken", "unawaken"));
            if (sender.hasPermission("vexosfruits.reload")) subs.add("reload");
            if (sender.hasPermission("vexosfruits.admin")) subs.add("debug");
            subs.stream().filter(s -> s.startsWith(args[0].toLowerCase())).forEach(out::add);
        } else if (args.length == 2 && List.of("give", "item", "awaken", "unawaken").contains(args[0].toLowerCase())) {
            Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase())).forEach(out::add);
        } else if (args.length == 3 && List.of("give", "item", "awaken", "unawaken").contains(args[0].toLowerCase())) {
            boolean onlyWake = args[0].equalsIgnoreCase("awaken") || args[0].equalsIgnoreCase("unawaken");
            Arrays.stream(FruitType.values()).filter(f -> !onlyWake || f.isAwakenable())
                    .map(FruitType::getId).filter(id -> id.startsWith(args[2].toLowerCase())).forEach(out::add);
        }
        return out;
    }
}
