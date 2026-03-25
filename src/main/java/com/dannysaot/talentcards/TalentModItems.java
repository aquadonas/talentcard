package com.dannysaot.talentcards;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class TalentModItems {

    private TalentModItems() {}

    public static final TalentOrbItem TALENT_ORB = register(
            "talent_orb", new TalentOrbItem(new Item.Settings().maxCount(1))
    );

    private static <T extends Item> T register(String name, T item) {
        Registry.register(Registries.ITEM, Identifier.of("talentcards", name), item);
        return item;
    }

    public static void register() {}
}
