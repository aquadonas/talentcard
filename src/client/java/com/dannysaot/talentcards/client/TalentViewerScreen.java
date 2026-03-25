package com.dannysaot.talentcards.client;

import com.dannysaot.talentcards.TalentCard;
import com.dannysaot.talentcards.TalentRegistry;
import com.dannysaot.talentcards.TalentRarity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.*;

@Environment(EnvType.CLIENT)
public class TalentViewerScreen extends Screen {

    private static final int PANEL_W    = 240;
    private static final int PANEL_H    = 200;
    private static final int ENTRY_H    = 42;
    private static final int SCROLL_SPD = 10;

    private final List<TalentCard> owned = new ArrayList<>();
    private int scrollOffset = 0;

    public TalentViewerScreen(Set<String> ownedIds) {
        super(Text.literal("My Talents"));
        for (String id : ownedIds) {
            TalentCard c = TalentRegistry.getById(id);
            if (c != null) owned.add(c);
        }
        owned.sort((a, b) -> b.rarity.ordinal() - a.rarity.ordinal());
    }

    @Override
    protected void init() {
        super.init();
        int px = width / 2 - PANEL_W / 2;
        int py = height / 2 - PANEL_H / 2;
        addDrawableChild(ButtonWidget.builder(
                Text.literal("§cClose"),
                btn -> close()
        ).position(px + PANEL_W - 40, py - 15).size(40, 13).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Establish GUI layer first
        super.render(ctx, mouseX, mouseY, delta);

        int px = width  / 2 - PANEL_W / 2;
        int py = height / 2 - PANEL_H / 2;

        // Header
        ctx.fill(px, py - 15, px + PANEL_W, py, 0xFF0A0A14);
        ctx.fill(px, py - 15, px + PANEL_W, py - 14, 0xFF4444AA);
        String header = owned.isEmpty()
                ? "§7My Talents  §8(none yet)"
                : "§fMy Talents  §7(" + owned.size() + "/30 unlocked)";
        ctx.drawCenteredTextWithShadow(textRenderer, header, width / 2, py - 12, 0xFFFFFFFF);

        // Panel
        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, 0xFF0A0A12);
        drawBorder(ctx, px, py, PANEL_W, PANEL_H, 0xFF333366, 1);

        if (owned.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "§7Use a Talent Orb to unlock your first talent.",
                    width / 2, py + PANEL_H / 2 - 4, 0xFFAAAAAA);
        } else {
            ctx.enableScissor(px + 2, py + 2, px + PANEL_W - 2, py + PANEL_H - 2);
            int ey = py + 4 - scrollOffset;
            for (TalentCard card : owned) {
                renderEntry(ctx, card, px + 4, ey, PANEL_W - 8);
                ey += ENTRY_H + 2;
            }
            ctx.disableScissor();
        }

        int totalH = owned.size() * (ENTRY_H + 2);
        if (totalH > PANEL_H - 8)
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "§8▲▼ scroll", width / 2, py + PANEL_H - 10, 0xFF555566);
    }

    private void renderEntry(DrawContext ctx, TalentCard card, int x, int y, int w) {
        int accent = rarityAccent(card.rarity);
        ctx.fill(x, y, x + w, y + ENTRY_H, 0xFF0F0F18);
        ctx.fill(x, y, x + 3, y + ENTRY_H, accent);
        renderStars(ctx, card.rarity, x + 8, y + 6, accent);
        ctx.drawTextWithShadow(textRenderer,
                card.rarity.colorCode + "§l" + card.name, x + 8, y + 15, accent);
        String tag = "§8[" + card.rarity.displayName + "]";
        ctx.drawTextWithShadow(textRenderer, tag, x + w - textRenderer.getWidth(tag) - 2, y + 6, accent);
        List<OrderedText> lines = textRenderer.wrapLines(Text.literal("§7" + card.description), w - 14);
        for (int i = 0; i < Math.min(lines.size(), 2); i++)
            ctx.drawText(textRenderer, lines.get(i), x + 8, y + 26 + i * 8, 0xFF888899, false);
    }

    private void renderStars(DrawContext ctx, TalentRarity rarity, int x, int y, int color) {
        for (int i = 0; i < rarity.stars; i++) {
            int sx = x + i * 6;
            ctx.fill(sx + 1, y,     sx + 3, y + 1, color);
            ctx.fill(sx,     y + 1, sx + 4, y + 2, color);
            ctx.fill(sx + 1, y + 2, sx + 3, y + 3, color);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmt, double vAmt) {
        int totalH    = owned.size() * (ENTRY_H + 2);
        int maxScroll = Math.max(0, totalH - PANEL_H + 8);
        scrollOffset  = (int) Math.max(0, Math.min(maxScroll, scrollOffset - vAmt * SCROLL_SPD));
        return true;
    }

    private static int rarityAccent(TalentRarity r) {
        return switch (r) {
            case COMMON    -> 0xFF888899;
            case UNCOMMON  -> 0xFF3399CC;
            case RARE      -> 0xFF4466EE;
            case EPIC      -> 0xFF9944CC;
            case LEGENDARY -> 0xFFCCAA00;
        };
    }

    private void drawBorder(DrawContext ctx, int x, int y, int w, int h, int col, int t) {
        ctx.fill(x,         y,         x + w,     y + t,     col);
        ctx.fill(x,         y + h - t, x + w,     y + h,     col);
        ctx.fill(x,         y,         x + t,     y + h,     col);
        ctx.fill(x + w - t, y,         x + w,     y + h,     col);
    }

    @Override public boolean shouldPause() { return false; }
    @Override protected void applyBlur(float delta) {}
}