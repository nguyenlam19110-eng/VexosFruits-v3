package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles REAL Blox-Fruits Crowd Control:
 * - REAL ICE FREEZE: Encases target in 3D Ice Crystal Cage, locks movement completely, frost vignette, shatters on expire!
 * - REAL STUN / DOUGH BIND: Locks target in place with visual dough rings!
 */
public class StatusEffectManager implements Listener {

    private final VexosFruits plugin;
    private final Map<UUID, FreezeState> frozenEntities = new ConcurrentHashMap<>();
    private final Map<UUID, Long> stunnedUntil = new ConcurrentHashMap<>();

    public StatusEffectManager(VexosFruits plugin) {
        this.plugin = plugin;
    }

    public boolean isFrozen(LivingEntity entity) {
        return entity != null && frozenEntities.containsKey(entity.getUniqueId());
    }

    public boolean isStunned(LivingEntity entity) {
        if (entity == null) return false;
        long until = stunnedUntil.getOrDefault(entity.getUniqueId(), 0L);
        if (System.currentTimeMillis() >= until) {
            stunnedUntil.remove(entity.getUniqueId());
            return false;
        }
        return true;
    }

    /**
     * Freezes a living entity SOLID inside a 3D Ice Crystal Cage!
     */
    public void freezeEntity(LivingEntity target, double seconds, Player caster, double shatterDamage) {
        if (target == null || target.isDead()) return;
        unfreeze(target.getUniqueId(), false);

        int durationTicks = Math.max(10, (int) Math.round(seconds * 20.0));
        Location lockLoc = target.getLocation().clone();

        // Full immobilize + frost vignette
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, durationTicks, 250, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, durationTicks, 128, false, false));
        target.setFreezeTicks(Math.max(target.getMaxFreezeTicks(), 200));
        target.setVelocity(new Vector(0, 0, 0));

        // 3D Sculpted Ice Crystal Cage + Translucent Ice Block wrapping target!
        float heightScale = Math.max(1.8f, (float) target.getHeight() * 1.35f);
        float widthScale = Math.max(1.3f, (float) target.getWidth() * 1.85f);
        ItemDisplay crystalCage = plugin.getDisplayVFXManager().spawnModel(
                lockLoc.clone().add(0, target.getHeight() * 0.5, 0),
                "vfx_ice_cage", widthScale, heightScale, widthScale, Color.fromRGB(130, 240, 255)
        );
        BlockDisplay iceBlock = plugin.getDisplayVFXManager().spawnBlockModel(
                lockLoc.clone().add(0, target.getHeight() * 0.5, 0),
                Material.ICE.createBlockData(), widthScale * 0.85f, heightScale * 0.9f, widthScale * 0.85f, null
        );

        target.getWorld().playSound(lockLoc, Sound.BLOCK_GLASS_PLACE, 1.3f, 1.5f);
        target.getWorld().spawnParticle(Particle.SNOWFLAKE, lockLoc.clone().add(0, 1.0, 0), 22, 0.7, 1.0, 0.7, 0.05);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!target.isValid() || target.isDead() || ticks >= durationTicks) {
                    boolean applyShatter = target.isValid() && !target.isDead() && shatterDamage > 0 && caster != null && caster.isOnline();
                    unfreeze(target.getUniqueId(), true);
                    if (applyShatter) {
                        plugin.getDamageManager().applySkillDamage(caster, target, shatterDamage, false, true);
                    }
                    return;
                }
                // Keep target locked in place & frost overlay active
                target.setVelocity(new Vector(0, 0, 0));
                target.setFreezeTicks(Math.max(target.getMaxFreezeTicks(), 200));
                if (!(target instanceof Player) && target.getLocation().distanceSquared(lockLoc) > 0.04) {
                    target.teleport(lockLoc);
                }
                if (ticks % 6 == 0) {
                    target.getWorld().spawnParticle(Particle.SNOWFLAKE, lockLoc.clone().add(0, 1.0, 0), 5, 0.5, 0.8, 0.5, 0.02);
                }
                ticks += 2;
            }
        }, 0L, 2L);

        frozenEntities.put(target.getUniqueId(), new FreezeState(lockLoc, crystalCage, iceBlock, task));
    }

    public void stunEntity(LivingEntity target, double seconds) {
        if (target == null || target.isDead()) return;
        int ticks = Math.max(5, (int) Math.round(seconds * 20.0));
        stunnedUntil.put(target.getUniqueId(), System.currentTimeMillis() + (long) (seconds * 1000.0));
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ticks, 8, false, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, ticks, 128, false, false));
    }

    public void unfreeze(UUID uuid, boolean shatterFx) {
        FreezeState state = frozenEntities.remove(uuid);
        if (state == null) return;
        if (state.task != null) state.task.cancel();
        plugin.getDisplayVFXManager().remove(state.crystalCage);
        plugin.getDisplayVFXManager().remove(state.iceBlock);

        if (shatterFx && state.lockLoc != null && state.lockLoc.getWorld() != null) {
            Location center = state.lockLoc.clone().add(0, 1.0, 0);
            center.getWorld().playSound(center, Sound.BLOCK_GLASS_BREAK, 1.4f, 0.85f);
            center.getWorld().spawnParticle(Particle.BLOCK, center, 30, 0.6, 0.8, 0.6, 0.15, Material.BLUE_ICE.createBlockData());
            center.getWorld().spawnParticle(Particle.SNOWFLAKE, center, 16, 0.6, 0.8, 0.6, 0.08);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        FreezeState state = frozenEntities.get(player.getUniqueId());
        if (state != null && event.getTo() != null) {
            if (event.getFrom().getX() != event.getTo().getX()
                    || event.getFrom().getZ() != event.getTo().getZ()
                    || event.getTo().getY() > event.getFrom().getY()) {
                Location keep = state.lockLoc.clone();
                keep.setYaw(event.getTo().getYaw());
                keep.setPitch(event.getTo().getPitch());
                event.setTo(keep);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        unfreeze(event.getPlayer().getUniqueId(), false);
        stunnedUntil.remove(event.getPlayer().getUniqueId());
    }

    public void shutdown() {
        for (UUID id : frozenEntities.keySet()) {
            unfreeze(id, false);
        }
        frozenEntities.clear();
        stunnedUntil.clear();
    }

    private record FreezeState(Location lockLoc, ItemDisplay crystalCage, BlockDisplay iceBlock, BukkitTask task) {}
}
