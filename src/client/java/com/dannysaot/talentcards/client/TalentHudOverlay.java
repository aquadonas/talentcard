package com.dannysaot.talentcards.client;

import com.dannysaot.talentcards.network.TalentPackets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class TalentHudOverlay {

    private static float pulseTimer  = 0f;
    public  static boolean hasPendingHand = false; // set by client when server notifies

    private static int getStarX(int screenWidth) { return screenWidth / 2 - 8; }
    private static final int STAR_Y    = 8;
    private static final int STAR_SIZE = 16;

    public static void register() {
        HudRenderCallback.EVENT.register(TalentHudOverlay::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !hasPendingHand) return;
        if (client.currentScreen != null) return;

        int screenW = ctx.getScaledWindowWidth();
        int starX   = getStarX(screenW);

        pulseTimer += tickCounter.getLastFrameDuration() * 0.05f;
        float pulse = (float)(Math.sin(pulseTimer * Math.PI * 2) * 0.5 + 0.5);

        // Outer glow ring
        int glowAlpha = (int)(pulse * 90);
        int glowSize  = (int)(pulse * 7);
        ctx.fill(starX - glowSize, STAR_Y - glowSize,
                 starX + STAR_SIZE + glowSize, STAR_Y + STAR_SIZE + glowSize,
                 (glowAlpha << 24) | 0xFFDD44);

        // Background
        ctx.fill(starX - 2, STAR_Y - 2, starX + STAR_SIZE + 2, STAR_Y + STAR_SIZE + 2,
                 0xDD111100);

        // Border (gold, pulsing brightness)
        int borderCol = 0xFF000000 | blendColor(0xCCAA00, 0xFFFF44, pulse);
        drawBorder(ctx, starX - 2, STAR_Y - 2, STAR_SIZE + 4, STAR_SIZE + 4, borderCol);

        // Star symbol
        ctx.drawCenteredTextWithShadow(client.textRenderer, "✦",
                starX + STAR_SIZE / 2, STAR_Y + 4,
                0xFF000000 | blendColor(0xFFDD44, 0xFFFFBB, pulse));

        // Hover tooltip
        double mx = client.mouse.getX() / client.getWindow().getScaleFactor();
        double my = client.mouse.getY() / client.getWindow().getScaleFactor();
        boolean hovering = mx >= starX - 2 && mx <= starX + STAR_SIZE + 2
                        && my >= STAR_Y - 2 && my <= STAR_Y + STAR_SIZE + 2;
        if (hovering) {
            ctx.drawTooltip(client.textRenderer,
                    Text.literal("§eYou have a Talent Hand to claim!\n§7Click to reveal your cards."),
                    (int) mx, (int) my);
        }
    }

    public static boolean handleClick(double mx, double my, int screenWidth) {
        if (!hasPendingHand) return false;
        int starX = getStarX(screenWidth);
        if (mx >= starX - 2 && mx <= starX + STAR_SIZE + 2
                && my >= STAR_Y - 2 && my <= STAR_Y + STAR_SIZE + 2) {
            ClientPlayNetworking.send(new TalentPackets.RequestOffersPayload());
            return true;
        }
        return false;
    }

    private static int blendColor(int a, int b, float t) {
        int ar = (a>>16)&0xFF, ag = (a>>8)&0xFF, ab = a&0xFF;
        int br = (b>>16)&0xFF, bg = (b>>8)&0xFF, bb = b&0xFF;
        return ((int)(ar+(br-ar)*t)<<16)|((int)(ag+(bg-ag)*t)<<8)|(int)(ab+(bb-ab)*t);
    }

    private static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int col) {
        ctx.fill(x,         y,         x+w,   y+1,   col);
        ctx.fill(x,         y+h-1,     x+w,   y+h,   col);
        ctx.fill(x,         y,         x+1,   y+h,   col);
        ctx.fill(x+w-1,     y,         x+w,   y+h,   col);
    }
}
