package com.vexos.fruits.manager;

import com.vexos.fruits.model.FruitType;
import org.bukkit.Location;
import org.bukkit.Sound;

public class SoundManager {
    public void playCast(FruitType type, Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        switch (type) {
            case DOUGH -> {
                loc.getWorld().playSound(loc, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.75f);
                loc.getWorld().playSound(loc, Sound.ENTITY_SLIME_ATTACK, 1.1f, 0.8f);
            }
            case ICE -> {
                loc.getWorld().playSound(loc, Sound.BLOCK_GLASS_BREAK, 1.1f, 1.3f);
                loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_HURT_FREEZE, 1.0f, 1.1f);
            }
            case BUDDHA -> {
                loc.getWorld().playSound(loc, Sound.BLOCK_BELL_RESONATE, 1.4f, 0.65f);
                loc.getWorld().playSound(loc, Sound.ENTITY_WARDEN_SONIC_BOOM, 0.9f, 1.2f);
            }
            case GRAVITY -> {
                loc.getWorld().playSound(loc, Sound.ENTITY_WARDEN_SONIC_CHARGE, 1.1f, 0.65f);
                loc.getWorld().playSound(loc, Sound.BLOCK_RESPAWN_ANCHOR_AMBIENT, 1.0f, 0.7f);
            }
        }
    }

    public void playExplosion(FruitType type, Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        switch (type) {
            case DOUGH -> {
                loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.85f);
                loc.getWorld().playSound(loc, Sound.ENTITY_SLIME_SQUISH, 1.2f, 0.65f);
            }
            case ICE -> {
                loc.getWorld().playSound(loc, Sound.BLOCK_GLASS_BREAK, 1.4f, 0.75f);
                loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 1.4f);
            }
            case BUDDHA -> {
                loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.2f, 0.9f);
                loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.75f);
            }
            case GRAVITY -> {
                loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.55f);
                loc.getWorld().playSound(loc, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.2f, 0.6f);
            }
        }
    }

    public void playCustom(Location loc, Sound sound, float vol, float pitch) {
        if (loc != null && loc.getWorld() != null && sound != null) loc.getWorld().playSound(loc, sound, vol, pitch);
    }
}
