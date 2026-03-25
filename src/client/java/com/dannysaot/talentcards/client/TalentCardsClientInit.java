package com.dannysaot.talentcards.client;

import com.dannysaot.talentcards.TalentCard;
import com.dannysaot.talentcards.network.TalentPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Set;

@Environment(EnvType.CLIENT)
public class TalentCardsClientInit implements ClientModInitializer {

    private static KeyBinding openHandKey;

    @Override
    public void onInitializeClient() {

        // Register HUD star overlay
        TalentHudOverlay.register();

        // Keybind to open talent hand (default H)
        openHandKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.talentcards.openhand", GLFW.GLFW_KEY_H, "Talent Cards")
        );

        // S2C: hand status — show/hide star icon
        ClientPlayNetworking.registerGlobalReceiver(
                TalentPackets.HandStatusPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        TalentHudOverlay.hasPendingHand = payload.hasPending())
        );

        // S2C: server sends card offers → open card screen
        ClientPlayNetworking.registerGlobalReceiver(
                TalentPackets.SendOffersPayload.ID,
                (payload, context) -> {
                    List<TalentCard> offers = payload.resolveCards();
                    context.client().execute(() -> {
                        if (!offers.isEmpty())
                            context.client().setScreen(new TalentCardScreen(offers));
                    });
                }
        );

        ClientPlayNetworking.registerGlobalReceiver(
                TalentPackets.PickConfirmedPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        TalentHudOverlay.hasPendingHand = false)
        );

        ClientPlayNetworking.registerGlobalReceiver(
                TalentPackets.OpenViewerPayload.ID,
                (payload, context) -> {
                    Set<String> owned = payload.ownedIds();
                    context.client().execute(() ->
                            context.client().setScreen(new TalentViewerScreen(owned)));
                }
        );

        // Press H to open talent hand when star is showing
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) return;
            if (!TalentHudOverlay.hasPendingHand) return;

            if (openHandKey.wasPressed()) {
                ClientPlayNetworking.send(new TalentPackets.RequestOffersPayload());
            }
        });
    }
}
