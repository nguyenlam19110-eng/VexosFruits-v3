package com.vexos.fruits.fruit;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.skill.dough.v1.*;
import com.vexos.fruits.skill.dough.v2.*;

public class DoughFruit extends Fruit {
    public DoughFruit(VexosFruits plugin) {
        super(FruitType.DOUGH);
        registerV1(new FriedDoughSkill(plugin));
        registerV1(new StickyDoughSkill(plugin));
        registerV1(new CarvedDoughSkill(plugin));
        registerV1(new RestlessDoughBarrageSkill(plugin));
        registerV1(new RollerDonutSkill(plugin));

        registerV2(new MissileJabSkill(plugin));
        registerV2(new PastryRiverSkill(plugin));
        registerV2(new PiercingClotheslineSkill(plugin));
        registerV2(new DoughFistFusilladeSkill(plugin));
        registerV2(new ScorchingDonutSkill(plugin));
    }
}
