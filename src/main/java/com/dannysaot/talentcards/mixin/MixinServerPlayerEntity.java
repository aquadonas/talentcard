package com.dannysaot.talentcards.mixin;

import com.dannysaot.talentcards.PlayerTalentData;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class MixinServerPlayerEntity {

    // ── Respawn ──────────────────────────────────────────────────────────────

    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void talentcards$onRespawn(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        PlayerTalentData.onRespawn(self.getUuid());
    }

    // ── On hurt: reflexes ────────────────────────────────────────────────────

    @Inject(method = "damage(Lnet/minecraft/entity/damage/DamageSource;F)Z",
            at = @At("HEAD"))
    private void talentcards$reflexesCheck(DamageSource source, float amount,
                                           CallbackInfoReturnable<Boolean> cir) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;

        if (!PlayerTalentData.hasTalent(self, "reflexes")) return;
        if (PlayerTalentData.isReflexOnCooldown(self.getUuid())) return;

        String attackerType = source.getAttacker() != null
                ? source.getAttacker().getClass().getName() : "";

        boolean isTitanAttack = attackerType.contains("Titan") || attackerType.contains("dannysaot");

        if (isTitanAttack && amount > 5f) {
            PlayerTalentData.grantIFrames(self.getUuid(), 10);
            PlayerTalentData.setReflexCooldown(self.getUuid());
        }
    }

    // ── On food eaten ────────────────────────────────────────────────────────

    private void talentcards$onEat(net.minecraft.world.World world, ItemStack stack,
                                   CallbackInfoReturnable<ItemStack> cir) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;

        FoodComponent food = stack.get(DataComponentTypes.FOOD);
        if (food == null) return;

        // iron_stomach
        if (PlayerTalentData.hasTalent(self, "iron_stomach")) {
            self.getHungerManager().add(2, 0f);
        }

        // field_rations
        if (PlayerTalentData.hasTalent(self, "field_rations")) {
            self.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 60, 0, false, false));
        }

        // adrenaline_bite
        if (PlayerTalentData.hasTalent(self, "adrenaline_bite")) {
            if (self.getHealth() <= 8f) {
                self.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1, false, false));
            }
        }
    }
}