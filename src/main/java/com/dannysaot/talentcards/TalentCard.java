package com.dannysaot.talentcards;

public final class TalentCard {
    public final String       id;
    public final String       name;
    public final String       description;
    public final TalentRarity rarity;

    public TalentCard(String id, String name, String description, TalentRarity rarity) {
        this.id          = id;
        this.name        = name;
        this.description = description;
        this.rarity      = rarity;
    }

    public String coloredName() {
        return rarity.colorCode + name;
    }
}
