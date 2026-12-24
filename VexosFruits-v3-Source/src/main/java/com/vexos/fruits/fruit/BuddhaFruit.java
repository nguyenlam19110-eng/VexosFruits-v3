package com.vexos.fruits.fruit;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.skill.buddha.BuddhaFormSkill;
import com.vexos.fruits.skill.buddha.v1.*;
import com.vexos.fruits.skill.buddha.v2.*;

public class BuddhaFruit extends Fruit {
    public BuddhaFruit(VexosFruits plugin) {
        super(FruitType.BUDDHA);
        registerV1(new BuddhaFormSkill(plugin, "buddha_transform", "<gradient:#ffe259:#ffa751><bold>Transform (V1)</bold></gradient>", false));
        registerV1(new BuddhaImpactSkill(plugin));
        registerV1(new BuddhaLeapSkill(plugin));
        registerV1(new BuddhaExplosionSkill(plugin));
        registerV1(new GoldenDashSkill(plugin));

        registerV2(new BuddhaFormSkill(plugin, "buddha_shift", "<gradient:#fff7ad:#ff9900><bold>Shift ★</bold></gradient>", true));
        registerV2(new HeavenlyImpactSkill(plugin));
        registerV2(new LightOfAnnihilationSkill(plugin));
        registerV2(new TwilightOfTheGodsSkill(plugin));
        registerV2(new RetributionDashSkill(plugin));
    }
}
