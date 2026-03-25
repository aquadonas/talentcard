package com.dannysaot.talentcards;

import java.util.*;
import java.util.stream.Collectors;

public final class TalentRegistry {

    private TalentRegistry() {}

    private static final Map<String, TalentCard> BY_ID = new LinkedHashMap<>();
    private static final List<TalentCard>        ALL   = new ArrayList<>();

    static {
        // ── COMMON ────────────────────────────────────────────────────────────
        reg("inertia",            "Inertia",            "Removes FOV change while hooking.",                                                TalentRarity.COMMON);
        reg("locked_in",          "Locked In",          "Screenshake while using ODM gear is reduced.",                                     TalentRarity.COMMON);
        reg("solid_footing",      "Solid Footing",      "You are knocked off your feet for a smaller duration.",                            TalentRarity.COMMON);
        reg("impulse",            "Impulse",            "Automatically swap to a spare set of blades when yours break.",                    TalentRarity.COMMON);
        reg("glider",             "Glider",             "Your upward lift while using ODM gear is slightly increased.",                     TalentRarity.COMMON);
        reg("anchor",             "Anchor",             "Your maximum hook distance is slightly increased.",                                TalentRarity.COMMON);
        reg("snap_hook",          "Snap Hook",          "Your hooks ease into position faster.",                                            TalentRarity.COMMON);
        reg("wide_arc",           "Wide Arc",           "Your blade air swing range is slightly increased.",                                TalentRarity.COMMON);
        reg("siphon",             "Siphon",             "Your gas depletes slightly less frequently.",                                      TalentRarity.COMMON);
        reg("soft_landing",       "Soft Landing",       "Your boost speed decays more slowly after releasing.",                             TalentRarity.COMMON);
        reg("familiar_skies",     "Familiar Skies",     "You feel more at ease in the air. Screenshake is further reduced.",               TalentRarity.COMMON);
        reg("light_frame",        "Light Frame",        "Your ODM gear feels lighter. Upward lift is increased slightly more.",             TalentRarity.COMMON);

        // ── UNCOMMON ──────────────────────────────────────────────────────────
        reg("conservationist",    "Conservationist",    "You consume slightly less gas while flying.",                                      TalentRarity.UNCOMMON);
        reg("precise_acrobatics", "Precise Acrobatics", "Boosting consumes less gas.",                                                      TalentRarity.UNCOMMON);
        reg("dire_situation",     "Dire Situation",     "While under 50% health, gas consumption is reduced.",                             TalentRarity.UNCOMMON);
        reg("cardio",             "Cardio",             "You run slightly faster.",                                                         TalentRarity.UNCOMMON);
        reg("momentum",           "Momentum",           "Dual hook pull speed is slightly increased.",                                      TalentRarity.UNCOMMON);
        reg("predator",           "Predator",           "Pure titans chase you at a slightly reduced speed.",                               TalentRarity.UNCOMMON);
        reg("flare_expert",       "Flare Expert",       "Your flares last longer and have slightly increased range.",                       TalentRarity.UNCOMMON);
        reg("slipstream",         "Slipstream",         "Your momentum lasts longer after unhooking.",                                      TalentRarity.UNCOMMON);
        reg("pressurized",        "Pressurized",        "Boosting consumes less gas than normal.",                                         TalentRarity.UNCOMMON);
        reg("chain_pull",         "Chain Pull",         "Your dual hook pull speed is slightly increased.",                                 TalentRarity.UNCOMMON);
        reg("sky_dancer",         "Sky Dancer",         "Your orbit speed while dual hooking is increased.",                               TalentRarity.UNCOMMON);
        reg("iron_will",          "Iron Will",          "Damage from titans eating you is reduced by 25%.",                                TalentRarity.UNCOMMON);
        reg("sidestep",           "Sidestep",           "The Female Titan's attack range against you is slightly reduced.",                 TalentRarity.UNCOMMON);
        reg("gap",                "Gap",                "The Attack Titan's attack range against you is slightly reduced.",                 TalentRarity.UNCOMMON);
        reg("distance",           "Distance",           "The Armored Titan's attack range against you is slightly reduced.",                TalentRarity.UNCOMMON);
        reg("pebble",             "Pebble",             "Rocks thrown by the Beast Titan deal 20% less damage to you.",                    TalentRarity.UNCOMMON);
        reg("snap_boost",         "Snap Boost",         "Your boost ramps up to full speed faster.",                                       TalentRarity.UNCOMMON);
        reg("tether_master",      "Tether Master",      "Your maximum hook distance is increased.",                                        TalentRarity.UNCOMMON);

        // ── RARE ──────────────────────────────────────────────────────────────
        reg("agile",              "Agile",              "Your base pull speed is slightly increased.",                                      TalentRarity.RARE);
        reg("hardened_body",      "Hardened Body",      "Your maximum health is slightly increased.",                                       TalentRarity.RARE);
        reg("durable_blades",     "Durable Blades",     "Your blades lose durability 20% slower.",                                         TalentRarity.RARE);
        reg("overclock",          "Overclock",          "Your boost ramps up faster, reaching top speed quicker.",                         TalentRarity.RARE);
        reg("iron_lungs",         "Iron Lungs",         "Gas consumption begins slightly later after hooking.",                            TalentRarity.RARE);
        reg("titan_bane",         "Titan's Bane",       "Damage from titans eating you is reduced by 50%.",                                TalentRarity.RARE);
        reg("veteran",            "Veteran",            "Titan attack and kick damage dealt to you is reduced by 10%.",                    TalentRarity.RARE);
        reg("orbit_master",       "Orbit Master",       "Your base orbit speed is increased.",                                             TalentRarity.RARE);
        reg("overextend",         "Overextend",         "Your orbit pull multiplier is increased, letting you swing wider.",               TalentRarity.RARE);
        reg("full_send",          "Full Send",          "Your boost orbit speed is increased.",                                            TalentRarity.RARE);
        reg("reach",              "Reach",              "Your blade air swing range is significantly increased.",                          TalentRarity.RARE);
        reg("stone_skin",         "Stone Skin",         "The Colossal Titan's smash attack deals less damage to you.",                     TalentRarity.RARE);
        reg("dodge",              "Dodge",              "The Female Titan's attacks deal less damage to you.",                              TalentRarity.RARE);
        reg("nimble",             "Nimble",             "The Female Titan's kicks deal less damage to you.",                               TalentRarity.RARE);
        reg("tank",               "Tank",               "The Armored Titan's kicks deal less damage to you.",                              TalentRarity.RARE);
        reg("stoic",              "Stoic",              "The Attack Titan's attacks deal less damage to you.",                             TalentRarity.RARE);
        reg("brace",              "Brace",              "The Attack Titan's kicks deal less damage to you.",                               TalentRarity.RARE);
        reg("beast_ward",         "Beast Ward",         "The Beast Titan's kick range against you is reduced.",                            TalentRarity.RARE);

        // ── EPIC ──────────────────────────────────────────────────────────────
        reg("first_strike",       "First Strike",       "Taking damage while at full health reduces the incoming damage.",                  TalentRarity.EPIC);
        reg("safety_line",        "Safety Line",        "You gain brief invincibility frames after being freed from a titan grip.",         TalentRarity.EPIC);
        reg("time_to_go",         "Time to Go",         "You gain a burst of speed after being freed from a titan grip.",                  TalentRarity.EPIC);
        reg("tempo",              "Tempo",              "Gas consumption is briefly reduced after killing a titan.",                        TalentRarity.EPIC);
        reg("adrenaline",         "Adrenaline",         "Your pull speed increases when you are below 30% health.",                        TalentRarity.EPIC);
        reg("untouchable",        "Untouchable",        "Titan attack range against you is slightly reduced.",                             TalentRarity.EPIC);
        reg("apex",               "Apex",               "Your upward lift is greatly increased, letting you soar higher.",                 TalentRarity.EPIC);
        reg("boulder",            "Boulder",            "The Armored Titan's attacks deal significantly less damage to you.",              TalentRarity.EPIC);
        reg("shockwave",          "Shockwave",          "The Colossal Titan's attacks deal less damage to you.",                           TalentRarity.EPIC);
        reg("duck",               "Duck",               "The Beast Titan's kicks deal less damage to you.",                                TalentRarity.EPIC);
        reg("far_wall",           "Far Wall",           "The Colossal Titan's attack range against you is reduced.",                       TalentRarity.EPIC);
        reg("out_of_range",       "Out of Range",       "The Colossal Titan's smash range against you is reduced.",                       TalentRarity.EPIC);

        // ── LEGENDARY ─────────────────────────────────────────────────────────
        reg("second_wind",        "Second Wind",        "When your gas hits zero, you receive a one-time emergency refill per life.",       TalentRarity.LEGENDARY);
        reg("resilience",         "Resilience",         "All damage from titan shifters is reduced by 10%.",                               TalentRarity.LEGENDARY);
        reg("reflexes",           "Reflexes",           "You gain brief invincibility frames when a titan swings at you.",                 TalentRarity.LEGENDARY);
        reg("emergency_gas",      "Emergency Gas",      "You carry a hidden emergency gas reserve that refills alongside your ODM gear.",  TalentRarity.LEGENDARY);
        reg("ghost",              "Ghost",              "Pure and small titans have a greatly reduced targeting range for you.",            TalentRarity.LEGENDARY);
        reg("apex_predator",      "Apex Predator",      "All titan attack, kick, and smash damage is reduced by 15%.",                    TalentRarity.LEGENDARY);
        reg("overdrive",          "Overdrive",          "Both your pull speed and orbit speed are increased simultaneously.",              TalentRarity.LEGENDARY);
        reg("immortal",           "Immortal",           "Taking lethal damage has a chance to leave you at 1 HP instead.",                TalentRarity.LEGENDARY);
    }

    private static void reg(String id, String name, String desc, TalentRarity rarity) {
        TalentCard card = new TalentCard(id, name, desc, rarity);
        BY_ID.put(id, card);
        ALL.add(card);
    }

    public static List<TalentCard> getAll() {
        return Collections.unmodifiableList(ALL);
    }

    public static TalentCard getById(String id) {
        return BY_ID.get(id);
    }

    public static List<TalentCard> rollN(Set<String> ownedIds, Random rng, int n) {
        List<TalentCard> result  = new ArrayList<>();
        List<String>     chosen  = new ArrayList<>();
        List<TalentCard> unowned = ALL.stream()
                .filter(c -> !ownedIds.contains(c.id))
                .collect(Collectors.toList());
        if (unowned.isEmpty()) return result;
        int attempts = 0;
        while (result.size() < n && attempts++ < 500) {
            TalentRarity bucket = TalentRarity.roll(rng);
            List<TalentCard> candidates = unowned.stream()
                    .filter(c -> c.rarity == bucket && !chosen.contains(c.id))
                    .collect(Collectors.toList());
            if (candidates.isEmpty())
                candidates = unowned.stream()
                        .filter(c -> !chosen.contains(c.id))
                        .collect(Collectors.toList());
            if (candidates.isEmpty()) break;
            TalentCard pick = candidates.get(rng.nextInt(candidates.size()));
            result.add(pick);
            chosen.add(pick.id);
        }
        return result;
    }

    public static List<TalentCard> rollThree(Set<String> ownedIds, Random rng) {
        return rollN(ownedIds, rng, 3);
    }
}
