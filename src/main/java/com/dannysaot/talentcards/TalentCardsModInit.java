package com.dannysaot.talentcards;

import com.dannysaot.talentcards.network.TalentServerPacketHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class TalentCardsModInit implements ModInitializer {

    @Override
    public void onInitialize() {
        TalentServerPacketHandler.register();
        TalentServerTickHandler.register();
        CommandRegistrationCallback.EVENT.register(TalentCardCommand::register);

        // On player join: tell them if they have a pending hand (star icon)
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            server.execute(() -> {
                var player  = handler.player;
                var storage = TalentStorage.get(server);
                boolean hasPending = storage.getPendingOffer(player.getUuid()) != null;
                if (hasPending) {
                    TalentServerPacketHandler.notifyHandAvailable(player);
                }
            });
        });
    }
}
