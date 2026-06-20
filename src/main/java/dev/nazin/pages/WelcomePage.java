package dev.nazin.pages;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class WelcomePage extends InteractiveCustomUIPage<WelcomePage.EventDataDto> {

    private static final String PAGE_LAYOUT = "Pages/WelcomePage.ui";
    private static final String ACTION_CLOSE = "Close";

    private final String username;

    public WelcomePage(@Nonnull PlayerRef playerRef, @Nonnull String username) {
        super(playerRef, CustomPageLifetime.CanDismiss, EventDataDto.CODEC);
        this.username = username;
    }

    @Override
    public void build(
        @Nonnull Ref<EntityStore> ref,
        @Nonnull UICommandBuilder cmd,
        @Nonnull UIEventBuilder events,
        @Nonnull Store<EntityStore> store
    ) {
        cmd.append(PAGE_LAYOUT);
        cmd.set("#Greeting.Text", "Ola, " + username + "!");

        events.addEventBinding(CustomUIEventBindingType.Activating, "#CloseButton", EventData.of("Action", ACTION_CLOSE));
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull EventDataDto data) {
        if (ACTION_CLOSE.equals(data.action)) {
            Player player = store.getComponent(ref, Player.getComponentType());
            if (player != null) {
                player.getPageManager().setPage(ref, store, Page.None);
            }
        }
    }

    public static class EventDataDto {
        public static final BuilderCodec<EventDataDto> CODEC = BuilderCodec.builder(EventDataDto.class, EventDataDto::new)
            .addField(new KeyedCodec<>("Action", Codec.STRING), (entry, s) -> entry.action = s, entry -> entry.action)
            .build();

        private String action;

        public EventDataDto() {
        }
    }
}
