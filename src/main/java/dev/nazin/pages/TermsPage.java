package dev.nazin.pages;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class TermsPage extends InteractiveCustomUIPage<TermsPage.EventDataDto> {

    private static final String PAGE_LAYOUT = "Pages/TermsPage.ui";
    private static final String ACTION_CHECK_CHANGE = "CheckChange";
    private static final String ACTION_ACCEPT = "Accept";
    private static final String ACTION_REJECT = "Reject";

    public TermsPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, EventDataDto.CODEC);
    }

    @Override
    public void build(
        @Nonnull Ref<EntityStore> ref,
        @Nonnull UICommandBuilder cmd,
        @Nonnull UIEventBuilder events,
        @Nonnull Store<EntityStore> store
    ) {
        cmd.append(PAGE_LAYOUT);

        events.addEventBinding(
            CustomUIEventBindingType.ValueChanged,
            "#AcceptCheckbox #CheckBox",
            new EventData()
                .append("Action", ACTION_CHECK_CHANGE)
                .append("@Accepted", "#AcceptCheckbox #CheckBox.Value"),
            false
        );
        events.addEventBinding(CustomUIEventBindingType.Activating, "#AcceptButton", EventData.of("Action", ACTION_ACCEPT));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#RejectButton", EventData.of("Action", ACTION_REJECT));
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull EventDataDto data) {
        if (data.action == null) return;

        switch (data.action) {
            case ACTION_CHECK_CHANGE: {
                UICommandBuilder cmd = new UICommandBuilder();
                cmd.set("#AcceptButton.Disabled", !data.accepted);
                cmd.set("#RejectButton.Disabled", !data.accepted);
                this.sendUpdate(cmd, null, false);
                break;
            }
            case ACTION_ACCEPT: {
                Player player = store.getComponent(ref, Player.getComponentType());
                if (player != null) {
                    this.playerRef.sendMessage(Message.raw("Termos aceitos. Bom jogo!"));
                    player.getPageManager().setPage(ref, store, Page.None);
                }
                break;
            }
            case ACTION_REJECT: {
                Player player = store.getComponent(ref, Player.getComponentType());
                if (player != null) {
                    this.playerRef.sendMessage(Message.raw("Voce recusou os termos."));
                    player.getPageManager().setPage(ref, store, Page.None);
                }
                break;
            }
        }
    }

    public static class EventDataDto {
        public static final BuilderCodec<EventDataDto> CODEC = BuilderCodec.builder(EventDataDto.class, EventDataDto::new)
            .addField(new KeyedCodec<>("Action", Codec.STRING), (entry, s) -> entry.action = s, entry -> entry.action)
            .addField(new KeyedCodec<>("@Accepted", Codec.BOOLEAN), (entry, b) -> entry.accepted = b, entry -> entry.accepted)
            .build();

        private String action;
        private boolean accepted;

        public EventDataDto() {
        }
    }
}
