package dev.obsidian.client.basefinder;

import dev.obsidian.client.basefinder.mc.BaseFinder;
import dev.obsidian.client.basefinder.mc.command.BaseFinderCommand;
import dev.obsidian.client.basefinder.mc.hud.BaseFinderHud;
import net.fabricmc.api.ClientModInitializer;

/** Startpunkt der Mod: Module, HUD-Liste und Chat-Befehle einschalten. */
public final class BaseFinderMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BaseFinder.init();
        BaseFinderHud.register();
        BaseFinderCommand.register();
    }
}
