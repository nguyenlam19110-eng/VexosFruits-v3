package com.vexos.fruits.fruit;

import com.vexos.fruits.VexosFruits;
import com.vexos.fruits.model.FruitType;
import com.vexos.fruits.skill.ice.v1.*;
import com.vexos.fruits.skill.ice.v2.*;

public class IceFruit extends Fruit {
    public IceFruit(VexosFruits plugin) {
        super(FruitType.ICE);
        registerV1(new IceSpearsSkill(plugin));
        registerV1(new IceSurgeSkill(plugin));
        registerV1(new IceBirdSkill(plugin));
        registerV1(new IceAgeSkill(plugin));
        registerV1(new FrostSlideSkill(plugin));

        registerV2(new ColdStormSkill(plugin));
        registerV2(new GlacialSurgeSkill(plugin));
        registerV2(new FrozenDragonSkill(plugin));
        registerV2(new AbsoluteZeroSkill(plugin));
        registerV2(new IceSkatingSkill(plugin));
    }
}
