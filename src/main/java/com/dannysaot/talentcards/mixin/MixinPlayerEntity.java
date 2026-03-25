package com.dannysaot.talentcards.mixin;

import com.dannysaot.talentcards.PlayerTalentData;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class MixinPlayerEntity {

    // ── Attribute modifier IDs ────────────────────────────────────────────────
    private static final Identifier HARDENED_BODY_ID    = Identifier.of("talentcards", "hardened_body");
    private static final Identifier CARDIO_ID           = Identifier.of("talentcards", "cardio");
    private static final Identifier SOLID_FOOTING_ID    = Identifier.of("talentcards", "solid_footing");
    private static final Identifier APEX_PREDATOR_AR_ID = Identifier.of("talentcards", "apex_predator_ar");
    private static final Identifier VETERAN_AR_ID       = Identifier.of("talentcards", "veteran_ar");
    private static final Identifier OVERDRIVE_ID        = Identifier.of("talentcards", "overdrive");
    private static final Identifier GHOST_ID            = Identifier.of("talentcards", "ghost");
    private static final Identifier AGILE_ID            = Identifier.of("talentcards", "agile");
    private static final Identifier REACH_ID            = Identifier.of("talentcards", "reach");
    private static final Identifier WIDE_ARC_ID         = Identifier.of("talentcards", "wide_arc");
    private static final Identifier FULL_SEND_ID        = Identifier.of("talentcards", "full_send");
    private static final Identifier TEMPO_SPEED_ID      = Identifier.of("talentcards", "tempo_speed");

    @Inject(method = "tick", at = @At("TAIL"))
    private void talentcards$tickAttributes(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) return;

        // ── Max health ────────────────────────────────────────────────────────
        // hardened_body: +4 HP (2 hearts)
        applyOrRemove(player, EntityAttributes.GENERIC_MAX_HEALTH, HARDENED_BODY_ID,
                4.0, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "hardened_body"));

        // ── Movement speed ────────────────────────────────────────────────────
        // cardio: +0.01 move speed (~6% faster)
        applyOrRemove(player, EntityAttributes.GENERIC_MOVEMENT_SPEED, CARDIO_ID,
                0.01, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "cardio"));

        // ── Knockback resistance ──────────────────────────────────────────────
        // solid_footing: +20% knockback resistance
        applyOrRemove(player, EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, SOLID_FOOTING_ID,
                0.2, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "solid_footing"));

        // ── Armor ─────────────────────────────────────────────────────────────
        // veteran_ar: +1 armor point (passive physical defense)
        applyOrRemove(player, EntityAttributes.GENERIC_ARMOR, VETERAN_AR_ID,
                1.0, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "veteran"));

        // apex_predator_ar: +2 armor points
        applyOrRemove(player, EntityAttributes.GENERIC_ARMOR, APEX_PREDATOR_AR_ID,
                2.0, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "apex_predator"));

        // ── Attack damage ─────────────────────────────────────────────────────
        // reach/wide_arc: +0.5 melee damage (represents extended blade range)
        applyOrRemove(player, EntityAttributes.GENERIC_ATTACK_DAMAGE, WIDE_ARC_ID,
                0.5, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "wide_arc"));

        applyOrRemove(player, EntityAttributes.GENERIC_ATTACK_DAMAGE, REACH_ID,
                1.0, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "reach"));

        // ── Step height ───────────────────────────────────────────────────────
        // agile: +0.3 step height (can step over blocks more easily while ODM)
        applyOrRemove(player, EntityAttributes.GENERIC_STEP_HEIGHT, AGILE_ID,
                0.3, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "agile"));

        // ── Luck (affects loot drops from titans) ─────────────────────────────
        // ghost: +1 luck — better drops from titan kills
        applyOrRemove(player, EntityAttributes.GENERIC_LUCK, GHOST_ID,
                1.0, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "ghost"));

        // overdrive: +2 luck — even better drops
        applyOrRemove(player, EntityAttributes.GENERIC_LUCK, OVERDRIVE_ID,
                2.0, EntityAttributeModifier.Operation.ADD_VALUE,
                PlayerTalentData.hasTalent(player, "overdrive"));

        // ── Passive status effects ────────────────────────────────────────────
        tickPassiveEffects(player);
    }

    private void tickPassiveEffects(ServerPlayerEntity player) {
        // dire_situation: speed boost when below 50% HP
        if (PlayerTalentData.hasTalent(player, "dire_situation")) {
            float hpRatio = player.getHealth() / player.getMaxHealth();
            if (hpRatio < 0.5f) {
                if (!player.hasStatusEffect(StatusEffects.SPEED)) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 0, false, false));
                }
            }
        }

        // safety_line: give brief regen after iframes expire (handled in PlayerTalentData)
        // tempo: speed boost after titan kill — applied in kill event (MixinServerPlayerEntity)
        // second_wind / emergency_gas: handled in MixinServerPlayerEntity on gas empty
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static void applyOrRemove(ServerPlayerEntity player,
                                      RegistryEntry<EntityAttribute> attribute,
                                      Identifier id,
                                      double amount,
                                      EntityAttributeModifier.Operation op,
                                      boolean shouldHave) {
        EntityAttributeInstance inst = player.getAttributeInstance(attribute);
        if (inst == null) return;
        boolean has = inst.getModifier(id) != null;
        if (shouldHave && !has)
            inst.addPersistentModifier(new EntityAttributeModifier(id, amount, op));
        else if (!shouldHave && has)
            inst.removeModifier(id);
    }
}