package com.vexos.fruits.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class PlayerFruitData {
    private final UUID playerId;
    private final Set<FruitType> ownedFruits = EnumSet.noneOf(FruitType.class);
    private final Set<FruitType> awakenedFruits = EnumSet.noneOf(FruitType.class);
    private final Set<FruitType> awakenedEnabled = EnumSet.noneOf(FruitType.class);
    private FruitType equippedFruit = null;

    public PlayerFruitData(UUID playerId) { this.playerId = playerId; }
    public UUID getPlayerId() { return playerId; }
    public Set<FruitType> getOwnedFruits() { return Collections.unmodifiableSet(ownedFruits); }
    public Set<FruitType> getAwakenedFruits() { return Collections.unmodifiableSet(awakenedFruits); }
    public boolean hasFruit(FruitType type) { return type != null && ownedFruits.contains(type); }
    public void addFruit(FruitType type) { if (type != null) ownedFruits.add(type); }

    public boolean hasAwakenedUnlocked(FruitType type) {
        return type != null && type.isAwakenable() && awakenedFruits.contains(type);
    }

    /** Returns true if player has unlocked V2 AND currently toggled V2 ON. */
    public boolean isUsingAwakened(FruitType type) {
        return hasAwakenedUnlocked(type) && awakenedEnabled.contains(type);
    }

    public void setAwakened(FruitType type, boolean unlocked) {
        if (type == null || !type.isAwakenable()) return;
        if (unlocked) {
            ownedFruits.add(type);
            awakenedFruits.add(type);
            awakenedEnabled.add(type);
        } else {
            awakenedFruits.remove(type);
            awakenedEnabled.remove(type);
        }
    }

    public boolean toggleAwakenedMode(FruitType type) {
        if (!hasAwakenedUnlocked(type)) return false;
        if (awakenedEnabled.contains(type)) {
            awakenedEnabled.remove(type);
            return false;
        } else {
            awakenedEnabled.add(type);
            return true;
        }
    }

    public FruitType getEquippedFruit() { return equippedFruit; }
    public void setEquippedFruit(FruitType equippedFruit) {
        if (equippedFruit != null && !ownedFruits.contains(equippedFruit)) ownedFruits.add(equippedFruit);
        this.equippedFruit = equippedFruit;
    }
}
