package com.vexos.fruits.fruit;

import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.model.SkillSlot;
import com.vexos.fruits.skill.Skill;

import java.util.*;

public abstract class Fruit {
    private final FruitType type;
    private final Map<SkillSlot, Skill> v1Skills = new EnumMap<>(SkillSlot.class);
    private final Map<SkillSlot, Skill> v2Skills = new EnumMap<>(SkillSlot.class);

    protected Fruit(FruitType type) { this.type = type; }

    protected void registerV1(Skill skill) { v1Skills.put(skill.getSlot(), skill); }
    protected void registerV2(Skill skill) { v2Skills.put(skill.getSlot(), skill); }

    public FruitType getType() { return type; }

    public Optional<Skill> getSkill(SkillSlot slot, boolean awakened) {
        if (awakened && v2Skills.containsKey(slot)) return Optional.ofNullable(v2Skills.get(slot));
        return Optional.ofNullable(v1Skills.get(slot));
    }

    public Collection<Skill> getAllSkills() {
        List<Skill> all = new ArrayList<>(v1Skills.values());
        all.addAll(v2Skills.values());
        return all;
    }
}
