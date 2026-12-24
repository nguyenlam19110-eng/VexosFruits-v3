package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.PlayerFruitData;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.buddha.BuddhaFormSkill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implements Blox-Fruits style Left-Click M1 Combos for ALL 4 Fruits!
 * - Dough V2: 4-Hit Extending Haki Dough Fist Combo (with finisher slam & shockwave!)
 * - Dough V1: 2-Hit Sticky Dough Jab
 * - Ice V1 & V2: 4-Hit Sculpted 3D Ice Trident Combo (4th hit freezes!)
 * - Buddha V1 & V2: Golden Palm Shockwave (colossal AoE when transformed!)
 * - Gravity: 3-Hit Telekinesis Slash + Floating Boulder Smash!
 */
public class M1ComboManager {

    private final VexosFruits plugin;
    private final Map<UUID, Long> lastM1Time = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> comboStep = new ConcurrentHashMap<>();

    public M1ComboManager(VexosFruits plugin) {
        this.plugin = plugin;
    }

    public void performM1(Player player) {
        PlayerFruitData data = plugin.getPlayerDataManager().getData(player);
        FruitType fruit = data.getEquippedFruit();
        if (fruit == null) return;

        long now = System.currentTimeMillis();
        long last = lastM1Time.getOrDefault(player.getUniqueId(), 0L);
        long cooldownMs = (fruit == FruitType.BUDDHA) ? 450L : 340L;
        if (now - last < cooldownMs) return;

        int step = (now - last > 1600L) ? 1 : (comboStep.getOrDefault(player.getUniqueId(), 0) + 1);
        lastM1Time.put(player.getUniqueId(), now);

        boolean v2 = data.isUsingAwakened(fruit);
        switch (fruit) {
            case DOUGH -> handleDoughM1(player, v2, step);
            case ICE -> handleIceM1(player, v2, step);
            case BUDDHA -> handleBuddhaM1(player, v2, step);
            case GRAVITY -> handleGravityM1(player, step);
        }
    }

    private void handleDoughM1(Player player, boolean v2, int step) {
        int maxCombo = v2 ? 4 : 2;
        int cur = ((step - 1) % maxCombo) + 1;
        comboStep.put(player.getUniqueId(), cur);

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        double reach = v2 ? 6.5 : 4.2;
        String fistModel = v2 ? "vfx_dough_fist_haki" : "vfx_dough_fist_v1";
        Color glow = v2 ? Color.fromRGB(255, 70, 30) : Color.fromRGB(255, 232, 195);

        if (v2 && cur == 4) {
            // Dough V2 4th Hit Finisher: Giant Haki Dough Uppercut/Slam + Shockwave!
            Location hitLoc = eye.clone().add(dir.clone().multiply(4.2));
            hitLoc.setDirection(dir);
            plugin.getDisplayVFXManager().spawnTemporaryModel(hitLoc, fistModel, 1.4f, 3.6f, 10, glow);
            plugin.getDisplayVFXManager().spawnExpandingRing(hitLoc, "vfx_buddha_ring", 1.0f, 4.5f, 10, Color.fromRGB(255, 120, 40));
            plugin.getSoundManager().playExplosion(FruitType.DOUGH, hitLoc);
            plugin.getParticleManager().spawnExplosion(FruitType.DOUGH, hitLoc, 3.5);
            for (LivingEntity target : plugin.getDamageManager().getTargetsInRadius(player, hitLoc, 3.8)) {
                if (plugin.getDamageManager().applySkillDamage(player, target, 6.5, true, false)) {
                    target.setVelocity(dir.clone().multiply(1.25).setY(0.55));
                }
            }
            return;
        }

        // Extending Mochi/Haki Punch!
        double sideOffset = (cur % 2 == 0) ? 0.6 : -0.6;
        Vector right = dir.clone().crossProduct(new Vector(0, 1, 0)).normalize().multiply(sideOffset);
        Location start = eye.clone().add(right).add(0, -0.25, 0);
        Location end = eye.clone().add(dir.clone().multiply(reach));
        end.setDirection(dir);

        ItemDisplay fist = plugin.getDisplayVFXManager().spawnModel(start, fistModel, v2 ? 2.1f : 1.5f, glow);
        if (fist != null) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (fist.isValid()) fist.teleport(end);
            }, 1L);
            Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getDisplayVFXManager().remove(fist), 6L);
        }
        plugin.getSoundManager().playCustom(start, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, v2 ? 0.8f : 1.1f);
        plugin.getParticleManager().spawnTrail(FruitType.DOUGH, end);

        for (LivingEntity target : plugin.getDamageManager().getTargetsInRadius(player, end, 2.8)) {
            if (plugin.getDamageManager().applySkillDamage(player, target, v2 ? 4.5 : 3.0, v2, false)) {
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, 1));
                target.setVelocity(dir.clone().multiply(0.45).setY(0.15));
            }
        }
    }

    private void handleIceM1(Player player, boolean v2, int step) {
        int cur = ((step - 1) % 4) + 1;
        comboStep.put(player.getUniqueId(), cur);

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        double reach = v2 ? 5.8 : 4.6;
        Location slashLoc = eye.clone().add(dir.clone().multiply(reach * 0.65));
        slashLoc.setDirection(dir);

        // Spawn 3D Ice Trident swinging slash!
        ItemDisplay trident = plugin.getDisplayVFXManager().spawnModel(slashLoc, "vfx_ice_trident", v2 ? 2.6f : 2.1f, Color.fromRGB(120, 240, 255));
        if (trident != null) {
            float startYaw = (cur % 2 == 0) ? -0.9f : 0.9f;
            float endYaw = -startYaw;
            plugin.getDisplayVFXManager().setTransform(trident, new Vector3f(), new Quaternionf().rotateY(startYaw).rotateX(0.4f), new Vector3f(2.4f, 2.4f, 2.4f), 1);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (trident.isValid()) {
                    plugin.getDisplayVFXManager().setTransform(trident, new Vector3f(), new Quaternionf().rotateY(endYaw).rotateX(0.4f), new Vector3f(2.4f, 2.4f, 2.4f), 3);
                }
            }, 1L);
            Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getDisplayVFXManager().remove(trident), 6L);
        }

        plugin.getSoundManager().playCustom(slashLoc, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.3f);
        plugin.getSoundManager().playCustom(slashLoc, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.9f, 1.4f);
        plugin.getParticleManager().spawnTrail(FruitType.ICE, slashLoc);

        for (LivingEntity target : plugin.getDamageManager().getTargetsInRadius(player, slashLoc, 3.0)) {
            if (plugin.getDamageManager().applySkillDamage(player, target, (cur == 4 ? 6.0 : 4.0) + (v2 ? 1.0 : 0.0), v2, true)) {
                target.setFreezeTicks(Math.min(target.getMaxFreezeTicks(), target.getFreezeTicks() + 60));
                if (cur == 4) {
                    // 4th hit freezes enemy solid for 1.1s!
                    plugin.getStatusEffectManager().freezeEntity(target, 1.1, player, 1.5);
                } else {
                    target.setVelocity(dir.clone().multiply(0.4).setY(0.15));
                }
            }
        }
    }

    private void handleBuddhaM1(Player player, boolean v2, int step) {
        int cur = ((step - 1) % 3) + 1;
        comboStep.put(player.getUniqueId(), cur);

        boolean transformed = plugin.getFruitManager().getFruit(FruitType.BUDDHA)
                .flatMap(f -> f.getSkill(SkillSlot.Z, v2))
                .map(s -> s instanceof BuddhaFormSkill bf && bf.isTransformed(player))
                .orElse(false);

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        double reach = transformed ? (v2 ? 7.5 : 5.8) : 3.8;
        double aoe = transformed ? (v2 ? 4.8 : 3.6) : 2.2;
        Location hitLoc = eye.clone().add(dir.clone().multiply(reach * 0.65));

        plugin.getSoundManager().playCustom(hitLoc, Sound.ENTITY_IRON_GOLEM_ATTACK, transformed ? 1.2f : 0.8f, 0.8f);
        plugin.getDisplayVFXManager().spawnExpandingRing(hitLoc, "vfx_buddha_ring", 0.8f, transformed ? (v2 ? 5.5f : 4.0f) : 2.2f, 8, Color.fromRGB(255, 215, 0));
        plugin.getParticleManager().spawnTrail(FruitType.BUDDHA, hitLoc);

        for (LivingEntity target : plugin.getDamageManager().getTargetsInRadius(player, hitLoc, aoe)) {
            if (plugin.getDamageManager().applySkillDamage(player, target, transformed ? (v2 ? 7.0 : 5.5) : 3.8, v2, false)) {
                target.setVelocity(dir.clone().multiply(transformed ? 0.9 : 0.45).setY(0.25));
            }
        }
    }

    private void handleGravityM1(Player player, int step) {
        int cur = ((step - 1) % 3) + 1;
        comboStep.put(player.getUniqueId(), cur);

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();

        if (cur == 3) {
            // 3rd Hit: Telekinetically hurl a glowing purple meteor boulder!
            plugin.getSoundManager().playCast(FruitType.GRAVITY, eye);
            plugin.getProjectileManager().launchModelProjectile(
                    player, FruitType.GRAVITY, "vfx_gravity_meteor", 1.7f, Color.fromRGB(180, 75, 255),
                    eye, dir, 1.5, 16.0, 2.0, false, true,
                    null,
                    impact -> {
                        plugin.getSoundManager().playExplosion(FruitType.GRAVITY, impact);
                        plugin.getParticleManager().spawnExplosion(FruitType.GRAVITY, impact, 3.2);
                        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, impact, 3.2)) {
                            if (plugin.getDamageManager().applySkillDamage(player, t, 6.0, false, true)) {
                                t.setVelocity(new Vector(0, -0.7, 0));
                            }
                        }
                    }
            );
            return;
        }

        // Hit 1 & 2: Purple Gravity Ring Slash pulling enemy slightly toward player
        Location hitLoc = eye.clone().add(dir.clone().multiply(4.2));
        plugin.getDisplayVFXManager().spawnExpandingRing(hitLoc, "vfx_gravity_ring", 0.6f, 3.2f, 8, Color.fromRGB(175, 65, 255));
        plugin.getSoundManager().playCustom(hitLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.7f, 1.5f);
        for (LivingEntity target : plugin.getDamageManager().getTargetsInRadius(player, hitLoc, 2.8)) {
            if (plugin.getDamageManager().applySkillDamage(player, target, 4.2, false, true)) {
                Vector pull = eye.toVector().subtract(target.getLocation().toVector()).normalize().multiply(0.35);
                target.setVelocity(pull);
            }
        }
    }

    public void cleanup(UUID uuid) {
        lastM1Time.remove(uuid);
        comboStep.remove(uuid);
    }
}
