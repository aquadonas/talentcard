package com.dannysaot.talentcards;

import java.util.Random;

public enum TalentRarity {
    COMMON    ("COMMON",    "§f", 1, 45),
    UNCOMMON  ("UNCOMMON",  "§a", 2, 25),
    RARE      ("RARE",      "§9", 2, 18),
    EPIC      ("EPIC",      "§5", 3,  9),
    LEGENDARY ("LEGENDARY", "§6", 4,  3);

    public final String displayName;
    public final String colorCode;
    public final int    stars;
    public final int    weight;

    TalentRarity(String displayName, String colorCode, int stars, int weight) {
        this.displayName = displayName;
        this.colorCode   = colorCode;
        this.stars       = stars;
        this.weight      = weight;
    }

    private static final int TOTAL_WEIGHT;
    static {
        int sum = 0;
        for (TalentRarity r : values()) sum += r.weight;
        TOTAL_WEIGHT = sum;
    }

    public static TalentRarity roll(Random rng) {
        int roll = rng.nextInt(TOTAL_WEIGHT);
        int cumulative = 0;
        for (TalentRarity r : values()) {
            cumulative += r.weight;
            if (roll < cumulative) return r;
        }
        return COMMON;
    }
}
