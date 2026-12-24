package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.fruit.Fruit;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.entity.Player;

import java.util.Optional;

public class SkillManager {
    private final VexosFruits plugin;
    public SkillManager(VexosFruits plugin) { this.plugin = plugin; }

    public void castSlot(Player player, SkillSlot slot, boolean shiftVariant) {
        if (plugin.getStatusEffectManager().isFrozen(player)) {
            player.sendActionBar(plugin.parseMiniMessage("<aqua><bold>❄ BẠN ĐANG BỊ ĐÓNG BĂNG!</bold></aqua>"));
            return;
        }
        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        FruitType equipped = data.getEquippedFruit();
        if (equipped == null) return;

        Optional<Fruit> fruitOpt = plugin.getFruitManager().getFruit(equipped);
        if (fruitOpt.isEmpty()) return;

        boolean v2 = data.isUsingAwakened(equipped);
        Optional<Skill> skillOpt = fruitOpt.get().getSkill(slot, v2);
        if (skillOpt.isEmpty()) return;

        Skill skill = skillOpt.get();
        if (plugin.getCooldownManager().isGloballyLocked(player)) return;

        if (plugin.getCooldownManager().isOnCooldown(player, skill.getId())) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player, skill.getId());
            String msg = plugin.getConfig().getString("messages.on-cooldown", "<red>Đang hồi chiêu <time>s")
                    .replace("<skill>", skill.getId()).replace("<time>", String.valueOf(rem));
            player.sendActionBar(plugin.parseMiniMessage(msg));
            return;
        }

        double cost = skill.getEnergyCost();
        if (!plugin.getEnergyManager().hasEnergy(player, cost)) {
            String msg = plugin.getConfig().getString("messages.not-enough-energy", "<red>Thiếu năng lượng (<cost> EN)")
                    .replace("<cost>", String.valueOf((int) cost));
            player.sendActionBar(plugin.parseMiniMessage(msg));
            return;
        }

        if (skill.execute(player, shiftVariant)) {
            plugin.getEnergyManager().consumeEnergy(player, cost);
            plugin.getCooldownManager().applyGlobalLockout(player);
            plugin.getCooldownManager().setCooldown(player, skill.getId(), skill.getCooldown());
            player.setCooldown(skill.getFallbackMaterial(), (int) (skill.getCooldown() * 20));
            player.sendActionBar(plugin.getEnergyManager().buildActionBarStatus(player, skill.getDisplayName()));
        }
    }
}
