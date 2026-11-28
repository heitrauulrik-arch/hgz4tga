package dev.obsidian.client.basefinder.mc.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.obsidian.client.basefinder.mc.BaseFinder;
import dev.obsidian.client.basefinder.mc.BaseFinderConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.function.BiConsumer;

/**
 * Chat-Befehle (laufen nur im Client, nichts wird an den Server geschickt):
 * <pre>
 * /basefinder                       Status
 * /basefinder reload                Einstellungsdatei neu laden
 * /basefinder chunkfinder an|aus
 * /basefinder inspector an|aus
 * /basefinder itemalarm an|aus
 * /basefinder hud an|aus
 * /basefinder alarm 1..10           Verdachtsfälle bis zum Chunk-Alarm
 * </pre>
 */
public final class BaseFinderCommand {

    private BaseFinderCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root = ClientCommandManager.literal("basefinder")
                    .executes(ctx -> { status(ctx.getSource()); return 1; })
                    .then(ClientCommandManager.literal("reload").executes(ctx -> {
                        BaseFinder.get().reloadConfig();
                        ctx.getSource().sendFeedback(msg("Einstellungen neu geladen"));
                        status(ctx.getSource());
                        return 1;
                    }))
                    .then(toggle("chunkfinder", "Chunk Finder", (c, v) -> c.chunkFinder.enabled = v))
                    .then(toggle("inspector", "Activity Inspector", (c, v) -> c.activityInspector.enabled = v))
                    .then(toggle("itemalarm", "Item-Alarm", (c, v) -> c.activityInspector.itemAlarm = v))
                    .then(toggle("hud", "HUD-Liste", (c, v) -> c.hudList = v));

            LiteralArgumentBuilder<FabricClientCommandSource> alarm = ClientCommandManager.literal("alarm");
            for (int i = 1; i <= 10; i++) {
                final int n = i;
                alarm.then(ClientCommandManager.literal(Integer.toString(n)).executes(ctx -> {
                    BaseFinder.get().config().chunkFinder.alarmThreshold = n;
                    BaseFinder.get().applyConfig();
                    ctx.getSource().sendFeedback(msg("Chunk-Alarm ab " + n + " Verdachtsfällen"));
                    return 1;
                }));
            }
            root.then(alarm);
            dispatcher.register(root);
        });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> toggle(
            String name, String label, BiConsumer<BaseFinderConfig, Boolean> setter) {
        return ClientCommandManager.literal(name)
                .then(ClientCommandManager.literal("an").executes(ctx -> set(ctx.getSource(), label, setter, true)))
                .then(ClientCommandManager.literal("aus").executes(ctx -> set(ctx.getSource(), label, setter, false)));
    }

    private static int set(FabricClientCommandSource src, String label,
                           BiConsumer<BaseFinderConfig, Boolean> setter, boolean value) {
        BaseFinder bf = BaseFinder.get();
        setter.accept(bf.config(), value);
        bf.applyConfig();
        src.sendFeedback(msg(label + (value ? " an" : " aus")));
        return 1;
    }

    private static void status(FabricClientCommandSource src) {
        BaseFinder bf = BaseFinder.get();
        BaseFinderConfig c = bf.config();
        String server = bf.scopeServer().isEmpty() ? "–" : bf.scopeServer();
        src.sendFeedback(msg("Server: " + server + " → " + (bf.isActive() ? "aktiv" : "inaktiv")));
        if (!bf.isActive() && !server.equals("–")) {
            src.sendFeedback(Text.literal("  Server in config/obsidian/basefinder.json unter allowedServers eintragen, dann /basefinder reload")
                    .formatted(Formatting.GRAY));
        }
        src.sendFeedback(Text.literal("  Chunk Finder: " + onOff(c.chunkFinder.enabled)
                + " · Alarm ab " + c.chunkFinder.alarmThreshold + " · markiert: " + bf.chunkFinder().highlighted().size()
                + " · Warteschlange: " + bf.chunkFinder().pendingScans()).formatted(Formatting.GRAY));
        src.sendFeedback(Text.literal("  Activity Inspector: " + onOff(c.activityInspector.enabled)
                + " · Schächte: " + bf.activityInspector().shafts().size()
                + " · Item-Alarm: " + onOff(c.activityInspector.itemAlarm)
                + String.format(" · letzte Suche %.1f ms", bf.activityInspector().lastDetectMs())).formatted(Formatting.GRAY));
        src.sendFeedback(Text.literal("  Erfasste Blockänderungen: " + bf.trackedEvents()).formatted(Formatting.GRAY));
    }

    private static String onOff(boolean b) { return b ? "an" : "aus"; }

    private static Text msg(String s) {
        return Text.empty().append(Text.literal("[Basefinder] ").formatted(Formatting.DARK_AQUA))
                .append(Text.literal(s).formatted(Formatting.WHITE));
    }
}
