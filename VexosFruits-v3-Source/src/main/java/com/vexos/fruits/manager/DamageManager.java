package com.vexos.fruits.manager;

import com.vexos.fruits.VexosFruits;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;

public class DamageManager {
    private final VexosFruits plugin;
    public DamageManager(VexosFruits plugin) { this.plugin = plugin; }

    public boolean canTarget(Player attacker, LivingEntity target) {
        if (attacker == null || target == null || target.getUniqueId().equals(attacker.getUniqueId())) return false;
        if (target.isDead() || target.isInvulnerable()) return false;
        if (target instanceof Player v) {
            if (v.getGameMode() == GameMode.CREATIVE || v.getGameMode() == GameMode.SPECTATOR) return false;
            if (plugin.getConfig().getBoolean("settings.respect-pvp-flag", true) && !v.getWorld().getPVP()) return false;
            if (plugin.getConfig().getBoolean("settings.respect-scoreboard-teams", true) && areTeammates(attacker, v)) return false;
        }
        return true;
    }

    private boolean areTeammates(Player a, Player b) {
        Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
        Team tA = sb.getEntryTeam(a.getName()), tB = sb.getEntryTeam(b.getName());
        return tA != null && tA.equals(tB) && !tA.allowFriendlyFire();
    }

    public boolean applySkillDamage(Player attacker, LivingEntity target, double baseDamage, boolean awakened, boolean magic) {
        if (!canTarget(attacker, target)) return false;
        double mult = plugin.getConfig().getDouble("settings.damage-multiplier", 1.0);
        double finalDamage = Math.max(0.5, baseDamage * mult);

        double before = target.getHealth() + target.getAbsorptionAmount();
        int ndt = target.getNoDamageTicks();
        DamageSource source = DamageSource.builder(magic ? DamageType.MAGIC : DamageType.PLAYER_ATTACK)
                .withCausingEntity(attacker).withDirectEntity(attacker).build();

        target.setNoDamageTicks(0);
        target.damage(finalDamage, source);
        boolean damaged = target.isDead() || (target.getHealth() + target.getAbsorptionAmount()) < before;
        if (!damaged) target.setNoDamageTicks(ndt);
        return damaged;
    }

    public List<LivingEntity> getTargetsInRadius(Player caster, Location center, double radius) {
        List<LivingEntity> out = new ArrayList<>();
        if (center == null || center.getWorld() == null || radius <= 0) return out;
        double r2 = radius * radius;
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (e instanceof LivingEntity le && canTarget(caster, le) && le.getLocation().distanceSquared(center) <= r2) out.add(le);
        }
        return out;
    }

    public boolean hasLineOfSight(Location from, Location to) {
        if (from == null || to == null || from.getWorld() == null || !from.getWorld().equals(to.getWorld())) return false;
        double d = from.distance(to);
        if (d < 0.25) return true;
        var hit = from.getWorld().rayTraceBlocks(from, to.toVector().subtract(from.toVector()).normalize(), d);
        return hit == null || hit.getHitBlock() == null;
    }
}
