package com.vexos.fruits.model;

import java.util.Arrays;
import java.util.Optional;

public enum FruitType {
    DOUGH("dough", "Dough Fruit", "<gradient:#fff3d6:#e89b3c><bold>DOUGH FRUIT</bold></gradient>", "dough_fruit", true),
    ICE("ice", "Ice Fruit", "<gradient:#b8f7ff:#2a9df4><bold>ICE FRUIT</bold></gradient>", "ice_fruit", true),
    BUDDHA("buddha", "Buddha Fruit", "<gradient:#ffe259:#ffa751><bold>BUDDHA FRUIT</bold></gradient>", "buddha_fruit", true),
    GRAVITY("gravity", "Gravity Fruit", "<gradient:#b967ff:#5d26c1><bold>GRAVITY FRUIT</bold></gradient>", "gravity_fruit", false);

    private final String id;
    private final String plainName;
    private final String displayName;
    private final String itemModelKey;
    private final boolean awakenable;

    FruitType(String id, String plainName, String displayName, String itemModelKey, boolean awakenable) {
        this.id = id;
        this.plainName = plainName;
        this.displayName = displayName;
        this.itemModelKey = itemModelKey;
        this.awakenable = awakenable;
    }

    public String getId() { return id; }
    public String getPlainName() { return plainName; }
    public String getDisplayName() { return displayName; }
    public String getItemModelKey() { return itemModelKey; }
    public boolean isAwakenable() { return awakenable; }

    public static Optional<FruitType> fromId(String input) {
        if (input == null || input.isBlank()) return Optional.empty();
        String norm = input.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(t -> t.id.equals(norm) || t.name().equalsIgnoreCase(norm))
                .findFirst();
    }
}
