package dev.obsidian.client.basefinder.mc.hud;

import dev.obsidian.client.basefinder.analysis.ChunkScorer;
import dev.obsidian.client.basefinder.analysis.PosKey;
import dev.obsidian.client.basefinder.analysis.ShaftDetector;
import dev.obsidian.client.basefinder.mc.BaseFinder;
import dev.obsidian.client.basefinder.mc.BaseFinderConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Kleine Liste rechts am Bildschirmrand: die nächsten Schächte und auffälligen Chunks
 * mit Entfernung und Himmelsrichtung. Funktioniert ohne Welt-Rendering.
 */
public final class BaseFinderHud {

    private static final int BG = 0x90101418;
    private static final int TITLE = 0xFF5DCAA5;
    private static final int SHAFT = 0xFFFF8A1F;
    private static final int CHUNK = 0xFF00E5D4;
    private static final int GRAY = 0xFFB4B2A9;

    private record Entry(double dist, String text, int color) {}

    private BaseFinderHud() {}

    public static void register() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.of("obsidian_basefinder", "finds"), BaseFinderHud::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        try {
            draw(ctx);
        } catch (Throwable t) {
            BaseFinder.LOG.debug("HUD-Fehler", t);   // HUD darf nie das Spiel stören
        }
    }

    private static void draw(DrawContext ctx) {
        BaseFinder bf = BaseFinder.get();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (bf == null || !bf.isActive() || mc.player == null || mc.options.hudHidden) return;
        BaseFinderConfig cfg = bf.config();
        if (!cfg.hudList) return;

        double px = mc.player.getX(), pz = mc.player.getZ();
        List<Entry> entries = new ArrayList<>();
        if (cfg.activityInspector.enabled) {
            for (ShaftDetector.Shaft s : bf.activityInspector().shafts()) {
                double dx = s.centerX() + 0.5 - px, dz = s.centerZ() + 0.5 - pz;
                entries.add(new Entry(Math.hypot(dx, dz),
                        "Schacht " + s.sizeLabel() + ", " + s.depth() + " tief · " + fmt(dx, dz), SHAFT));
            }
        }
        if (cfg.chunkFinder.enabled) {
            for (Map.Entry<Long, ChunkScorer.Verdict> e : bf.chunkFinder().highlighted().entrySet()) {
                double cx = (PosKey.chunkX(e.getKey()) << 4) + 8, cz = (PosKey.chunkZ(e.getKey()) << 4) + 8;
                double dx = cx - px, dz = cz - pz;
                entries.add(new Entry(Math.hypot(dx, dz),
                        "Chunk " + e.getValue().cases() + " Fälle · " + fmt(dx, dz), CHUNK));
            }
        }
        if (entries.isEmpty()) return;
        entries.sort((a, b) -> Double.compare(a.dist(), b.dist()));
        int shown = Math.min(cfg.hudMaxEntries, entries.size());

        TextRenderer tr = mc.textRenderer;
        String title = "Funde (" + entries.size() + ")";
        int width = tr.getWidth(title);
        for (int i = 0; i < shown; i++) width = Math.max(width, tr.getWidth(entries.get(i).text()));

        int lineH = tr.fontHeight + 2;
        int x = ctx.getScaledWindowWidth() - width - 8;
        int y = ctx.getScaledWindowHeight() / 3;
        ctx.fill(x - 4, y - 4, x + width + 4, y + lineH * (shown + 1) + 2, BG);
        ctx.drawTextWithShadow(tr, title, x, y, TITLE);
        for (int i = 0; i < shown; i++) {
            Entry en = entries.get(i);
            ctx.drawTextWithShadow(tr, en.text(), x, y + lineH * (i + 1), i == 0 ? en.color() : mix(en.color()));
        }
    }

    /** Entfernung + Himmelsrichtung, z. B. "230 m NO". In Minecraft ist -Z Norden, +X Osten. */
    static String fmt(double dx, double dz) {
        int dist = (int) Math.round(Math.hypot(dx, dz));
        if (dist < 3) return "hier";
        double angle = Math.toDegrees(Math.atan2(dx, -dz));      // 0° = Norden, im Uhrzeigersinn
        if (angle < 0) angle += 360;
        String[] dirs = {"N", "NO", "O", "SO", "S", "SW", "W", "NW"};
        return dist + " m " + dirs[(int) Math.round(angle / 45.0) % 8];
    }

    private static int mix(int argb) {
        // weiter entfernte Funde etwas blasser
        return (argb & 0xFF000000) | (((argb >> 16 & 0xFF) + (GRAY >> 16 & 0xFF)) / 2 << 16)
                | (((argb >> 8 & 0xFF) + (GRAY >> 8 & 0xFF)) / 2 << 8) | (((argb & 0xFF) + (GRAY & 0xFF)) / 2);
    }
}
