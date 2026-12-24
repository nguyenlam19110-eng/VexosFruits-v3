package com.vexos.fruits.listener;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.buddha.BuddhaFormSkill;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CombatListener implements Listener {
    private final VexosFruits plugin;
    private final Map<UUID, Long> seismicJumpCd = new ConcurrentHashMap<>();

    public CombatListener(VexosFruits plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        Action action = event.getAction();

        // Eat 3D physical fruit on Right-Click
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            Optional<FruitType> phys = plugin.getFruitManager().getPhysicalFruitType(held);
            if (phys.isPresent()) {
                event.setCancelled(true);
                FruitType type = phys.get();
                held.setAmount(held.getAmount() - 1);
                plugin.getFruitManager().equipFruit(player, type);
                plugin.getParticleManager().spawnExplosion(type, player.getLocation().add(0, 1.0, 0), 3.8);
                plugin.getSoundManager().playCast(type, player.getLocation());
                player.sendMessage(plugin.parseMiniMessage("<gold><bold>★ BẠN ĐÃ ĂN </bold></gold>" + type.getDisplayName() + "<green>! Chuột trái: M1 | Chuột phải: Skill!"));
                return;
            }
        }

        if (!plugin.getFruitManager().isSkillItem(held)) return;
        event.setCancelled(true);

        // LEFT CLICK -> M1 COMBO (Dough V2 Haki Fist, Ice Trident, Buddha Shockwave Palm, Gravity Telekinesis)!
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            if (!plugin.getStatusEffectManager().isFrozen(player)) {
                plugin.getM1ComboManager().performM1(player);
            }
            return;
        }

        // RIGHT CLICK -> CAST SKILL (Z / X / C / V / F)
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            SkillSlot.fromHotbarIndex(player.getInventory().getHeldItemSlot())
                    .ifPresent(slot -> plugin.getSkillManager().castSlot(player, slot, player.isSneaking()));
        }
    }

    // Trigger M1 Combo even when directly left-clicking an entity!
    @EventHandler
    public void onEntityLeftClick(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!plugin.getFruitManager().isSkillItem(held)) return;
        if (!plugin.getStatusEffectManager().isFrozen(player)) {
            plugin.getM1ComboManager().performM1(player);
        }
    }

    // PASSIVES: Ice Frost Walker (Auto-freeze water!) + Buddha V2 Seismic Jump & Water Walking!
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getTo() == null) return;
        Player player = event.getPlayer();
        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        FruitType eq = data.getEquippedFruit();
        if (eq == null) return;

        // 1. ICE PASSIVE: Permanently freezes water under feet like Blox Fruits Frost Walker!
        if (eq == FruitType.ICE) {
            Location under = event.getTo().clone().add(0, -1, 0);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Block b = under.clone().add(dx, 0, dz).getBlock();
                    if (b.getType() == Material.WATER) {
                        b.setType(Material.FROSTED_ICE);
                        Bukkit.getScheduler().runTaskLater(plugin, () -> {
                            if (b.getType() == Material.FROSTED_ICE) b.setType(Material.WATER);
                        }, 70L);
                    }
                }
            }
        }

        // 2. BUDDHA V2 PASSIVES: Water Walking + Seismic Jump Shockwave!
        if (eq == FruitType.BUDDHA && data.isUsingAwakened(FruitType.BUDDHA)) {
            boolean transformed = plugin.getFruitManager().getFruit(FruitType.BUDDHA)
                    .flatMap(f -> f.getSkill(SkillSlot.Z, true))
                    .map(s -> s instanceof BuddhaFormSkill bf && bf.isTransformed(player))
                    .orElse(false);

            if (transformed) {
                // Stand/walk on water surface without sinking
                if (event.getTo().getBlock().getType() == Material.WATER || event.getTo().clone().add(0, -0.35, 0).getBlock().getType() == Material.WATER) {
                    if (player.getVelocity().getY() < 0.05) {
                        player.setVelocity(player.getVelocity().setY(0.14));
                    }
                }
                // Seismic Jump shockwave
                if (event.getTo().getY() > event.getFrom().getY() + 0.25) {
                    long now = System.currentTimeMillis();
                    if (now - seismicJumpCd.getOrDefault(player.getUniqueId(), 0L) >= 1800L) {
                        seismicJumpCd.put(player.getUniqueId(), now);
                        plugin.getParticleManager().spawnRing(FruitType.BUDDHA, player.getLocation(), 4.5, 22);
                        plugin.getSoundManager().playCustom(player.getLocation(), Sound.ENTITY_IRON_GOLEM_STEP, 1.3f, 0.65f);
                        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, player.getLocation(), 4.5)) {
                            if (plugin.getDamageManager().applySkillDamage(player, t, 3.5, true, false)) {
                                t.setVelocity(new Vector(0, 0.45, 0));
                            }
                        }
                    }
                }
            }
        }
    }

    @EventHandler public void onDrop(PlayerDropItemEvent e) { if (plugin.getFruitManager().isSkillItem(e.getItemDrop().getItemStack())) e.setCancelled(true); }
    @EventHandler public void onSwap(PlayerSwapHandItemsEvent e) { if (plugin.getFruitManager().isSkillItem(e.getMainHandItem()) || plugin.getFruitManager().isSkillItem(e.getOffHandItem())) e.setCancelled(true); }
    @EventHandler public void onInvClick(InventoryClickEvent e) { if (plugin.getFruitManager().isSkillItem(e.getCurrentItem()) || plugin.getFruitManager().isSkillItem(e.getCursor())) e.setCancelled(true); }
    @EventHandler public void onDeath(PlayerDeathEvent e) { e.getDrops().removeIf(plugin.getFruitManager()::isSkillItem); plugin.getFruitManager().cleanupPlayer(e.getEntity()); }
    @EventHandler public void onQuit(PlayerQuitEvent e) { plugin.getFruitManager().cleanupPlayer(e.getPlayer()); plugin.getCooldownManager().clearAll(e.getPlayer().getUniqueId()); seismicJumpCd.remove(e.getPlayer().getUniqueId()); }
}
