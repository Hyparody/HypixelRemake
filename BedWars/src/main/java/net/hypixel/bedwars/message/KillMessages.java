package net.hypixel.bedwars.message;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.HashMap;

public class KillMessages {
    public enum KillMessageType {
        MELEE, VOID, FALL_DAMAGE, BOW, GOLEM, BED_DESTROY
    }

    @Getter
    @NoArgsConstructor
    public static class MessageSet {
        private final Map<KillMessageType, String> messages = new HashMap<>();

        public MessageSet(String... messages) {
            KillMessageType[] types = KillMessageType.values();
            int len = Math.min(types.length, messages.length);
            for (int i = 0; i < len; i ++) {
                this.messages.put(types[i], messages[i]);
            }
        }

        public String getMessage(KillMessageType type, String victim, String killer) {
            return messages.get(type).replaceAll("#v#", victim).replaceAll("#k#", killer);
        }
    }

    public static final MessageSet defaultMessage = new MessageSet(
            "#v#§7 was killed by #k#§7.",
            "#v#§7 was knocked into the void by #k#§7.",
            "#v#§7 was knocked off a cliff by #k#§7.",
            "#v#§7 was shot by #k#§7.",
            "#v#§7 was killed by #k#'s Dream Defender.",
            "#v#§7's Bed was destroyed by #k#§7."
    );
}
