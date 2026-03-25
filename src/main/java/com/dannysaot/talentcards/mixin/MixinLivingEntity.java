package com.dannysaot.talentcards.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;G
import com.dannysaot.talentcards.PlayerTalentData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    private DamageSource talentcards$source;

    // Capture DamageSource at method start
    @Inject(method = "damage", at = @At("HEAD"))
    private void talentcards$captureSource(DamageSource source, float amount,
                                           CallbackInfoReturnable<Boolean> cir) {
        this.talentcards$source = source;
    }

    // Modify damage amount safely
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float talentcards$modifyDamage(float amount) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) return amount;

        DamageSource source = this.talentcards$source;
        if (source == null) return amount;

        // IFrames
        if (PlayerTalentData.hasIFrames(player.getUuid())) return 0f;

        String attackerType = source.getAttacker() != null
                ? source.getAttacker().getClass().getName() : "";
        String sourceName = source.getName();

        boolean isTitanAttack  = attackerType.contains("dannysaot") || attackerType.contains("Titan");
        boolean isShifter      = attackerType.contains("Attack") || attackerType.contains("Female")
                || attackerType.contains("Colossal") || attackerType.contains("Armored")
                || attackerType.contains("Beast");

        boolean isFemale   = attackerType.contains("Female");
        boolean isArmored  = attackerType.contains("Armored");
        boolean isAttack   = attackerType.contains("AttackTitan");
        boolean isColossal = attackerType.contains("Colossal");
        boolean isBeast    = attackerType.contains("Beast");

        boolean isEating = sourceName.contains("eat");
        boolean isKick   = sourceName.contains("kick");
        boolean isSmash  = sourceName.contains("smash");
        boolean isRock   = sourceName.contains("rock") || attackerType.contains("Rock");

        // ── Talents ──

        if (isEating && PlayerTalentData.hasTalent(player, "iron_will"))
            amount *= 0.75f;

        if (isEating && PlayerTalentData.hasTalent(player, "titan_bane"))
            amount *= 0.5f;

        if (isTitanAttack && PlayerTalentData.hasTalent(player, "veteran"))
            amount *= 0.9f;

        if (isTitanAttack && PlayerTalentData.hasTalent(player, "apex_predator"))
            amount *= 0.85f;

        if (isShifter && PlayerTalentData.hasTalent(player, "resilience"))
            amount *= 0.9f;

        if (isFemale && !isKick && PlayerTalentData.hasTalent(player, "dodge"))
            amount *= 0.8f;

        if (isFemale && isKick && PlayerTalentData.hasTalent(player, "nimble"))
            amount *= 0.8f;

        if (isArmored && isKick && PlayerTalentData.hasTalent(player, "tank"))
            amount *= 0.8f;

        if (isArmored && !isKick && PlayerTalentData.hasTalent(player, "boulder"))
            amount *= 0.7f;

        if (isAttack && !isKick && PlayerTalentData.hasTalent(player, "stoic"))
            amount *= 0.8f;

        if (isAttack && isKick && PlayerTalentData.hasTalent(player, "brace"))
            amount *= 0.8f;

        if (isColossal && !isSmash && PlayerTalentData.hasTalent(player, "shockwave"))
            amount *= 0.8f;

        if (isColossal && isSmash && PlayerTalentData.hasTalent(player, "stone_skin"))
            amount *= 0.75f;

        if (isBeast && isKick && PlayerTalentData.hasTalent(player, "duck"))
            amount *= 0.8f;

        if (isRock && PlayerTalentData.hasTalent(player, "pebble"))
            amount *= 0.8f;

        if (PlayerTalentData.hasTalent(player, "first_strike")
                && player.getHealth() >= player.getMaxHealth())
            amount *= 0.7f;

        return amount;
    }


    // ── Immortal: survive lethal damage ──────────────────────────────────────

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void talentcards$immortal(DamageSource source, float amount,
                                      CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) return;

        if (!PlayerTalentData.hasTalent(player, "immortal")) return;
        if (PlayerTalentData.isImmortalOnCooldown(player.getUuid())) return;

        float hp = player.getHealth();

        if (hp - amount <= 0f && hp > 1f) {
            player.setHealth(1f);
            PlayerTalentData.setImmortalCooldown(player.getUuid());

            player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.REGENERATION, 60, 1, false, false
            ));

            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    // ── Adrenaline ───────────────────────────────────────────────────────────

    @Inject(method = "damage", at = @At("TAIL"))
    private void talentcards$adrenalineCheck(DamageSource source, float amount,
                                             CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) return;

        if (!PlayerTalentData.hasTalent(player, "adrenaline")) return;

        float hpRatio = player.getHealth() / player.getMaxHealth();

        if (hpRatio < 0.3f) {
            player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.SPEED, 60, 1, false, false
            ));
        }
    }

    // ── Time To Go (escape boost) ────────────────────────────────────────────

    @Inject(method = "damage", at = @At("TAIL"))
    private void talentcards$lastStand(DamageSource source, float amount,
                                       CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayerEntity player)) return;

        if (!PlayerTalentData.hasTalent(player, "time_to_go")) return;

        String attackerType = source.getAttacker() != null
                ? source.getAttacker().getClass().getName() : "";

        if (attackerType.contains("Grab") || attackerType.contains("grab")) {
            player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.SPEED, 100, 2, false, false
            ));
        }
    }
}