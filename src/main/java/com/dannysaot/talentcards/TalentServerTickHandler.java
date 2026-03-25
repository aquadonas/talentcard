package com.dannysaot.talentcards;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class TalentServerTickHandler {

    private TalentServerTickHandler() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(TalentServerTickHandler::onTick);
    }

    private static void onTick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            // Tick iframes down
            PlayerTalentData.tickIFrames(player.getUuid());

            // Tick tempo down
            PlayerTalentData.tickTempo(player.getUuid());
        }
    }
}
