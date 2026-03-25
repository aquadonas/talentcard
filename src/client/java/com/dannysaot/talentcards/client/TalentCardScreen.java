package com.dannysaot.talentcards.client;

import com.dannysaot.talentcards.TalentCard;
import com.dannysaot.talentcards.TalentRarity;
import com.dannysaot.talentcards.network.TalentPackets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

@Environment(EnvType.CLIENT)
public class TalentCardScreen extends Screen {

    private static final int HOVER_LOCK_TICKS = 10;

    private static final Identifier TEX_COMMON    = Identifier.of("talentcards", "textures/gui/card_common.png");
    private static final Identifier TEX_RARE      = Identifier.of("talentcards", "textures/gui/card_rare.png");
    private static final Identifier TEX_EPIC      = Identifier.of("talentcards", "textures/gui/card_epic.png");
    private static final Identifier TEX_LEGENDARY = Identifier.of("talentcards", "textures/gui/card_legendary.png");
    private static final Identifier TEX_FOLD      = Identifier.of("talentcards", "textures/gui/card_fold.png");

    private final List<TalentCard> offers;
    private final int[] hoverTicks;
    private int lastHovered = -1;

    public TalentCardScreen(List<TalentCard> offers) {
        super(Text.literal("Choose a Talent"));
        this.offers = offers;
        this.hoverTicks = new int[offers.size() + 1];
        if (client != null)
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 0.6f));
    }

    // Dynamic sizing based on screen width
    private int totalCards() { return offers.size() + 1; }

    private int cardW() {
        int available = width - 40;
        return Math.min(128, (available - (totalCards() - 1) * cardGap()) / totalCards());
    }

    private int cardH() {
        return (int)(cardW() * 1.5f);
    }

    private int cardGap() {
        return Math.max(6, width / 100);
    }

    private int startX() {
        return (width - (totalCards() * cardW() + (totalCards() - 1) * cardGap())) / 2;
    }

    private int startY() {
        return (height - cardH()) / 2;
    }

    @Override
    protected void init() {
        super.init();
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), button -> {
            if (client != null) client.setScreen(null);
        }).dimensions(width - 50, 10, 40, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Something deep within you has woken..."),
                width / 2, startY() - 22, 0xFFFFFF);

        int sx = startX(), sy = startY();

        for (int i = 0; i < offers.size(); i++) {
            int cx = sx + i * (cardW() + cardGap());
            int cy = sy;
            boolean hovered = isHovered(mouseX, mouseY, cx, cy);

            if (hovered && lastHovered == i) { if (hoverTicks[i] < HOVER_LOCK_TICKS) hoverTicks[i]++; }
            else if (hovered) { lastHovered = i; }
            else if (lastHovered == i) { hoverTicks[i] = 0; }

            boolean ready = hoverTicks[i] >= HOVER_LOCK_TICKS;
            drawCard(ctx, cardTex(offers.get(i).rarity), offers.get(i), cx, cy, hovered, ready, i, false);
        }

        int fi = offers.size();
        int fx = sx + fi * (cardW() + cardGap());
        int fy = sy;
        boolean fh = isHovered(mouseX, mouseY, fx, fy);

        if (fh && lastHovered == fi) { if (hoverTicks[fi] < HOVER_LOCK_TICKS) hoverTicks[fi]++; }
        else if (fh) { lastHovered = fi; }
        else if (lastHovered == fi) { hoverTicks[fi] = 0; }

        boolean fr = hoverTicks[fi] >= HOVER_LOCK_TICKS;
        drawCard(ctx, TEX_FOLD, null, fx, fy, fh, fr, fi, true);
    }

    private void drawCard(DrawContext ctx, Identifier tex, TalentCard card,
                          int x, int y, boolean hovered, boolean ready, int idx, boolean isFold) {

        int cw = cardW(), ch = cardH();
        ctx.drawTexture(tex, x, y, 0, 0, cw, ch, cw, ch);

        int cx = x + cw / 2;
        int wrapWidth = cw - 10;

        if (isFold) {
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§5§lFold"), cx, y + 12, 0xFFBB88FF);
            String desc = "Skip this hand. Get an extra card next time. Cannot stack.";
            List<OrderedText> dl = textRenderer.wrapLines(Text.literal("§7" + desc), wrapWidth);
            int descY = y + 27 + ((ch - 24 - 3 - dl.size() * 9) / 2);
            for (int i = 0; i < dl.size(); i++)
                ctx.drawCenteredTextWithShadow(textRenderer, dl.get(i), cx, descY + i * 9, 0xFF9977CC);

            if (hovered && ready)
                ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§d▶ Click to fold ◀"), cx, y + ch + 4, 0xFFAA88FF);

        } else {
            List<OrderedText> nl = textRenderer.wrapLines(Text.literal("§f§l" + card.name), wrapWidth);
            int nameY = y + 5 + ((18 - nl.size() * 9) / 2);
            for (int i = 0; i < nl.size(); i++)
                ctx.drawCenteredTextWithShadow(textRenderer, nl.get(i), cx, nameY + i * 9, 0xFFFFFFFF);

            List<OrderedText> dl = textRenderer.wrapLines(Text.literal("§7" + card.description), wrapWidth);
            int descY = y + 27 + ((ch - 24 - 3 - dl.size() * 9) / 2);
            for (int i = 0; i < dl.size(); i++)
                ctx.drawCenteredTextWithShadow(textRenderer, dl.get(i), cx, descY + i * 9, 0xFFCCBB99);

            if (hovered && ready)
                ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("§e▶ Click to select ◀"), cx, y + ch + 4, 0xFFFFEE44);
        }
    }

    private boolean isHovered(int mx, int my, int cx, int cy) {
        return mx >= cx && mx <= cx + cardW() && my >= cy && my <= cy + cardH();
    }

    private static Identifier cardTex(TalentRarity r) {
        return switch(r) {
            case COMMON, UNCOMMON -> TEX_COMMON;
            case RARE -> TEX_RARE;
            case EPIC -> TEX_EPIC;
            case LEGENDARY -> TEX_LEGENDARY;
        };
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn != 0) return false;

        int sx = startX(), sy = startY();

        for (int i = 0; i < offers.size(); i++) {
            int cx = sx + i * (cardW() + cardGap());
            if (isHovered((int) mx, (int) my, cx, sy)) {
                ClientPlayNetworking.send(new TalentPackets.PickCardPayload(offers.get(i).id));
                if (client != null) client.setScreen(null);
                return true;
            }
        }

        int fx = sx + offers.size() * (cardW() + cardGap());
        if (isHovered((int) mx, (int) my, fx, sy)) {
            ClientPlayNetworking.send(new TalentPackets.FoldPayload());
            if (client != null) client.setScreen(null);
            return true;
        }

        return super.mouseClicked(mx, my, btn);
    }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean shouldPause() { return false; }
    @Override protected void applyBlur(float delta) {}
}