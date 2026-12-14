package pl.enjoyer.visuals;

import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;

public class HudRenderer {
    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof ConfigScreen) return;
        Config c = Config.I;
        if (c.infoHud) drawInfo(ctx, mc, c);
        if (c.targetHud && EnjoyerVisuals.target != null) drawTarget(ctx, mc, c, EnjoyerVisuals.target);
    }

    private static void drawInfo(DrawContext ctx, MinecraftClient mc, Config c) {
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) ping = e.getLatency();
        }
        String[] lines = {
                mc.getSession().getUsername(),
                "Wersja: " + SharedConstants.getGameVersion().getName(),
                "FPS: " + mc.getCurrentFps(),
                "Ping: " + (mc.isInSingleplayer() ? "-" : ping + " ms")
        };
        int w = 0;
        for (String s : lines) w = Math.max(w, mc.textRenderer.getWidth(s));
        int x = 6, y = 6, h = lines.length * 11 + 6;
        ctx.fill(x, y, x + w + 10, y + h, 0xB0101014);
        ctx.fill(x, y, x + 2, y + h, Config.COLORS[c.infoColor]);
        for (int i = 0; i < lines.length; i++)
            ctx.drawTextWithShadow(mc.textRenderer, lines[i], x + 6, y + 4 + i * 11, i == 0 ? Config.COLORS[c.infoColor] : 0xFFEEEEEE);
    }

    private static void drawTarget(DrawContext ctx, MinecraftClient mc, Config c, LivingEntity t) {
        int col = Config.COLORS[c.targetColor];
        int w = 140, h = 44;
        int x = ctx.getScaledWindowWidth() / 2 + 20 + c.targetX;
        int y = ctx.getScaledWindowHeight() / 2 + 20 + c.targetY;

        ctx.fill(x, y, x + w, y + h, 0xC0101014);
        ctx.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 40, y + 6, 0xFFFFFFFF);

        float hp = Math.max(0, t.getHealth()), max = Math.max(1, t.getMaxHealth());
        float frac = Math.min(1f, hp / max);
        ctx.fill(x + 40, y + 20, x + w - 8, y + 26, 0xFF2A2A30);
        ctx.fill(x + 40, y + 20, x + 40 + (int) ((w - 48) * frac), y + 26, col);
        ctx.drawTextWithShadow(mc.textRenderer, String.format("%.1f / %.1f", hp, max), x + 40, y + 29, 0xFFBBBBBB);

        int cx = x + 20, cy = y + h / 2, r = 14;
        double t0 = (System.currentTimeMillis() % 100000) / 1000.0 * c.targetRingSpeed * Math.PI;
        if (c.targetRingStyle == 0) {
            for (int i = 0; i < 60; i++) {
                double a = t0 + i * (Math.PI * 2 / 60.0);
                int alpha = (int) (255 * (i / 60.0));
                int color = (alpha << 24) | (col & 0xFFFFFF);
                int px = cx + (int) Math.round(Math.cos(a) * r);
                int py = cy + (int) Math.round(Math.sin(a) * r);
                ctx.fill(px - 1, py - 1, px + 1, py + 1, color);
            }
        } else if (c.targetRingStyle == 1) {
            for (int i = 0; i < 8; i++) {
                double a = t0 + i * Math.PI / 4;
                int px = cx + (int) Math.round(Math.cos(a) * r);
                int py = cy + (int) Math.round(Math.sin(a) * r);
                ctx.fill(px - 1, py - 1, px + 2, py + 2, col);
            }
        }
        ctx.drawCenteredTextWithShadow(mc.textRenderer, String.valueOf((int) Math.ceil(hp)), cx, cy - 4, 0xFFFFFFFF);
    }
}
