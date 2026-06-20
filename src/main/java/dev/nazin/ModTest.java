package dev.nazin;

import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import dev.nazin.commands.TermsCommand;
import dev.nazin.commands.WelcomeCommand;
import dev.nazin.config.ModConfig;
import dev.nazin.listeners.PlayerJoinListener;

import javax.annotation.Nonnull;

public class ModTest extends JavaPlugin {

    private static Config<ModConfig> config = null;

    public ModTest(@Nonnull JavaPluginInit init) {
        super(init);
        config = this.withConfig("config", ModConfig.CODEC);
    }

    @Override
    protected void setup() {
        config.save();

        this.getCommandRegistry().registerCommand(new WelcomeCommand("welcome", "Mostra tela de boas-vindas"));
        this.getCommandRegistry().registerCommand(new TermsCommand("terms", "Mostra os termos de uso"));

        if (getConfig().get().isEnableWelcomeMessage()) {
            this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, PlayerJoinListener::onPlayerReady);
        }
    }

    public static Config<ModConfig> getConfig() {
        return config;
    }
}
