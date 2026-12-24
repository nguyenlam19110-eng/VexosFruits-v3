package com.vexos.fruits.skill.buddha;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Shared transformation base for Buddha V1 (Transform) and Buddha V2 (Shift). */
public class BuddhaFormSkill extends Skill {
    private final NamespacedKey scaleKey;
    private final NamespacedKey reachKey;
    private final NamespacedKey armorKey;
    private final Map<UUID, BukkitTask> activeTasks = new ConcurrentHashMap<>();
    private final Map<UUID, ItemDisplay> haloDisplays = new ConcurrentHashMap<>();

    public BuddhaFormSkill(VexosFruits plugin, String id, String displayName, boolean v2) {
        super(plugin, id, displayName, FruitType.BUDDHA, SkillSlot.Z, Material.TOTEM_OF_UNDYING, v2);
        this.scaleKey = new NamespacedKey(plugin, "buddha_scale");
        this.reachKey = new NamespacedKey(plugin, "buddha_reach");
        this.armorKey = new NamespacedKey(plugin, "buddha_armor");
    }

    public boolean isTransformed(Player p) { return p != null && activeTasks.containsKey(p.getUniqueId()); }

    @Override
    public List<String> getDescription() {
        if (isAwakenedSkill()) {
            return List.of(
                    "<gold>[V2 AWAKENED] <gray>Sét đánh biến thân Phật Vàng 2.7x + Hào Quang 3D khổng lồ!",
                    "<gray>Giảm 50% sát thương, tầm đánh +3.5, đi trên nước & nhảy địa chấn!"
            );
        }
        return List.of(
                "<gray>[V1] Biến thân Phật Vàng 2.0x, giảm 40% sát thương & tăng tầm đánh +2.0.",
                "<yellow>Đánh thức (V2) → Shift (2.7x + Hào Quang 3D + Đi trên nước)!"
        );
    }

    @Override
    public boolean execute(Player player, boolean shiftVariant) {
        if (isTransformed(player)) {
            cleanup(player);
            plugin.getSoundManager().playCustom(player.getLocation(), Sound.BLOCK_BEACON_DEACTIVATE, 1.2f, 0.8f);
            return true;
        }
        boolean v2 = isAwakenedSkill();
        double scaleMult = plugin.getConfig().getDouble("skills." + getId() + ".scale-multiplier", v2 ? 2.7 : 2.0) - 1.0;
        double reachBonus = plugin.getConfig().getDouble("skills." + getId() + ".reach-bonus", v2 ? 3.5 : 2.0);
        int duration = (int) (plugin.getConfig().getDouble("skills." + getId() + ".duration-seconds", v2 ? 35.0 : 25.0) * 20);

        applyMod(player, Attribute.SCALE, scaleKey, scaleMult, AttributeModifier.Operation.ADD_SCALAR);
        applyMod(player, Attribute.ENTITY_INTERACTION_RANGE, reachKey, reachBonus, AttributeModifier.Operation.ADD_NUMBER);
        applyMod(player, Attribute.ARMOR, armorKey, v2 ? 12.0 : 6.0, AttributeModifier.Operation.ADD_NUMBER);

        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, v2 ? 2 : 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, duration, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, duration, 0, false, false));

        Location loc = player.getLocation();
        if (v2) loc.getWorld().strikeLightningEffect(loc);
        plugin.getSoundManager().playExplosion(FruitType.BUDDHA, loc);
        plugin.getParticleManager().spawnExplosion(FruitType.BUDDHA, loc.clone().add(0, 2.0, 0), getRange());
        plugin.getDisplayVFXManager().spawnExpandingRing(loc, "vfx_buddha_ring", 1.2f, (float) getRange() * 1.1f, 14, Color.fromRGB(255, 220, 40));

        for (LivingEntity t : plugin.getDamageManager().getTargetsInRadius(player, loc, getRange())) {
            if (plugin.getDamageManager().applySkillDamage(player, t, getDamage(), v2, false)) {
                t.setVelocity(t.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.4).setY(0.55));
            }
        }

        float haloSize = v2 ? 5.8f : 3.2f;
        ItemDisplay halo = plugin.getDisplayVFXManager().spawnModel(loc.clone().add(0, v2 ? 3.0 : 2.1, 0), "vfx_buddha_halo", haloSize, Color.fromRGB(255, 220, 40));
        if (halo != null) haloDisplays.put(player.getUniqueId(), halo);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead() || ticks >= duration) { cleanup(player); return; }
                Location pLoc = player.getLocation();
                Vector back = pLoc.getDirection().setY(0).normalize().multiply(v2 ? -0.75 : -0.45);
                Location hLoc = pLoc.clone().add(back.getX(), v2 ? 3.2 : 2.2, back.getZ());
                hLoc.setYaw(pLoc.getYaw());
                hLoc.setPitch(0);
                if (halo != null && halo.isValid()) {
                    halo.teleport(hLoc);
                    plugin.getDisplayVFXManager().setTransform(halo, new Vector3f(),
                            new Quaternionf().rotateZ(ticks * (v2 ? 0.08f : 0.04f)), new Vector3f(haloSize, haloSize, haloSize), 2);
                }
                if (ticks % 10 == 0) plugin.getParticleManager().spawnRing(FruitType.BUDDHA, pLoc, v2 ? 3.4 : 2.0, 16);
                ticks += 2;
            }
        }, 0L, 2L);
        activeTasks.put(player.getUniqueId(), task);
        return true;
    }

    private void applyMod(Player p, Attribute a, NamespacedKey k, double amt, AttributeModifier.Operation op) {
        AttributeInstance inst = p.getAttribute(a);
        if (inst == null) return;
        inst.removeModifier(k);
        inst.addTransientModifier(new AttributeModifier(k, amt, op));
    }

    @Override
    public void cleanup(Player p) {
        if (p == null) return;
        BukkitTask t = activeTasks.remove(p.getUniqueId());
        if (t != null) t.cancel();
        ItemDisplay h = haloDisplays.remove(p.getUniqueId());
        if (h != null) plugin.getDisplayVFXManager().remove(h);
        for (Attribute a : new Attribute[]{Attribute.SCALE, Attribute.ENTITY_INTERACTION_RANGE, Attribute.ARMOR}) {
            AttributeInstance inst = p.getAttribute(a);
            if (inst != null) {
                inst.removeModifier(scaleKey);
                inst.removeModifier(reachKey);
                inst.removeModifier(armorKey);
            }
        }
        p.removePotionEffect(PotionEffectType.GLOWING);
    }
}
