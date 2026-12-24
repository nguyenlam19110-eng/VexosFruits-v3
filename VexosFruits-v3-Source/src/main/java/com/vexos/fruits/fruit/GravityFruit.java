package com.vexos.fruits.fruit;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.skill.gravity.*;

public class GravityFruit extends Fruit {
    public GravityFruit(VexosFruits plugin) {
        super(FruitType.GRAVITY);
        registerV1(new SingularitySkill(plugin));
        registerV1(new OrbitalChainSkill(plugin));
        registerV1(new GravitationalPrisonSkill(plugin));
        registerV1(new AsteroidCrashSkill(plugin));
        registerV1(new BoulderFlightSkill(plugin));
    }
}
