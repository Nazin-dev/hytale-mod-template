package dev.nazin.config;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class ModConfig {

    public static final BuilderCodec<ModConfig> CODEC = BuilderCodec.builder(ModConfig.class, ModConfig::new)
        .append(
            new KeyedCodec<>("EnableWelcomeMessage", Codec.BOOLEAN),
            (config, value, extraInfo) -> config.enableWelcomeMessage = value,
            (config, extraInfo) -> config.enableWelcomeMessage
        )
        .add()
        .build();

    private boolean enableWelcomeMessage;

    private ModConfig() {
    }

    public boolean isEnableWelcomeMessage() {
        return enableWelcomeMessage;
    }
}
