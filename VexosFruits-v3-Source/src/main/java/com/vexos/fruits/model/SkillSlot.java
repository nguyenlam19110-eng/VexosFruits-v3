package com.vexos.fruits.model;

import java.util.Optional;

public enum SkillSlot {
    Z(0, "Z"),
    X(1, "X"),
    C(2, "C"),
    V(3, "V"),
    F(4, "F");

    private final int hotbarIndex;
    private final String keyLabel;

    SkillSlot(int hotbarIndex, String keyLabel) {
        this.hotbarIndex = hotbarIndex;
        this.keyLabel = keyLabel;
    }

    public int getHotbarIndex() { return hotbarIndex; }
    public String getKeyLabel() { return keyLabel; }

    public static Optional<SkillSlot> fromHotbarIndex(int index) {
        for (SkillSlot slot : values()) {
            if (slot.hotbarIndex == index) return Optional.of(slot);
        }
        return Optional.empty();
    }
}
