package com.dannysaot.talentcards.network;

import com.dannysaot.talentcards.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.*;

public final class TalentServerPacketHandler {

    private TalentServerPacketHandler() {}

    public static void register() {
        PayloadTypeRegistry.playC2S().register(TalentPackets.RequestOffersPayload.ID, TalentPackets.RequestOffersPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TalentPackets.PickCardPayload.ID,      TalentPackets.PickCardPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TalentPackets.FoldPayload.ID,          TalentPackets.FoldPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TalentPackets.SendOffersPayload.ID,    TalentPackets.SendOffersPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TalentPackets.PickConfirmedPayload.ID, TalentPackets.PickConfirmedPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TalentPackets.OpenViewerPayload.ID,    TalentPackets.OpenViewerPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TalentPackets.HandStatusPayload.ID,    TalentPackets.HandStatusPayload.CODEC);

        // C2S: client clicked star — send locked offer
        ServerPlayNetworking.registerGlobalReceiver(
                TalentPackets.RequestOffersPayload.ID,
                (payload, context) -> context.server().execute(() -> {
                    ServerPlayerEntity player = context.player();
                    TalentStorage storage = TalentStorage.get(context.server());
                    List<String> pending = storage.getPendingOffer(player.getUuid());
                    if (pending == null || pending.isEmpty()) {
                        player.sendMessage(Text.literal("§cYou don't have a Talent Hand available."), false);
                        return;
                    }
                    ServerPlayNetworking.send(player, new TalentPackets.SendOffersPayload(pending));
                })
        );

        // C2S: client picked a card
        ServerPlayNetworking.registerGlobalReceiver(
                TalentPackets.PickCardPayload.ID,
                (payload, context) -> context.server().execute(() -> {
                    ServerPlayerEntity player = context.player();
                    TalentCard card = TalentRegistry.getById(payload.cardId());
                    if (card == null) return;

                    TalentStorage storage = TalentStorage.get(context.server());
                    List<String> pending = storage.getPendingOffer(player.getUuid());
                    if (pending == null || !pending.contains(card.id)) return;

                    if (storage.hasTalent(player.getUuid(), card.id)) {
                        player.sendMessage(Text.literal("§cYou already have that talent."), false);
                        return;
                    }

                    storage.addTalent(player.getUuid(), card.id);
                    storage.clearPendingOffer(player.getUuid());

                    // Hide star icon
                    ServerPlayNetworking.send(player, new TalentPackets.HandStatusPayload(false));
                    ServerPlayNetworking.send(player, new TalentPackets.PickConfirmedPayload(card.id));
                    player.sendMessage(Text.literal(
                            "§aUnlocked: " + card.coloredName() + " §8[" + card.rarity.displayName + "]"), false);
                })
        );

        // C2S: client folded
        ServerPlayNetworking.registerGlobalReceiver(
                TalentPackets.FoldPayload.ID,
                (payload, context) -> context.server().execute(() -> {
                    ServerPlayerEntity player = context.player();
                    TalentStorage storage = TalentStorage.get(context.server());
                    storage.clearPendingOffer(player.getUuid());

                    // Hide star icon after fold too
                    ServerPlayNetworking.send(player, new TalentPackets.HandStatusPayload(false));

                    if (!storage.hasFoldBonus(player.getUuid())) {
                        storage.setFoldBonus(player.getUuid(), true);
                        player.sendMessage(Text.literal(
                                "§5You folded. §7Next Talent Hand will offer §d4 cards§7."), false);
                    } else {
                        player.sendMessage(Text.literal(
                                "§5You folded. §8(Fold bonus already pending)"), false);
                    }
                })
        );
    }

    /** Sends HandStatusPayload(true) to show the star icon. Called from TalentCardCommand. */
    public static void notifyHandAvailable(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, new TalentPackets.HandStatusPayload(true));
    }
}
