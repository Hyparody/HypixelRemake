package net.hypixel.bedwars.message;

import lombok.Getter;
import lombok.NoArgsConstructor;
import net.hypixel.util.registry.Registry;

import java.util.Map;
import java.util.HashMap;

public class KillMessages {
    public enum KillMessageType {
        MELEE, VOID, FALL_DAMAGE, BOW, GOLEM, BED_DESTROY
    }

    @Getter
    public static class MessageSet {
        private final String displayName;
        private final Map<KillMessageType, String> messages = new HashMap<>();
        private final Map<KillMessageType, String> finalMessages;

        public MessageSet(String displayName, String... messages) {
            this.displayName = displayName;
            KillMessageType[] types = KillMessageType.values();
            int len = Math.min(types.length, messages.length);
            for (int i = 0; i < len; i ++) {
                this.messages.put(types[i], messages[i]);
            }
            if (messages.length > types.length) {
                finalMessages = new HashMap<>();
                for (int i = types.length; i < messages.length; i++) {
                    finalMessages.put(types[i - types.length], messages[i]);
                }
            } else {
                finalMessages = null;
            }
        }

        public String getMessage(KillMessageType type, String victim, String killer, boolean finalKill) {
            String message = messages.get(type).replaceAll("#v#", victim).replaceAll("#k#", killer);
            if (finalKill) {
                if (finalMessages == null) {
                    message += " &b&lFINAL KILL!";
                } else {
                    message = finalMessages.get(type).replaceAll("#v#", victim).replaceAll("#k#", killer);
                    // TODO Add placeholder for final kill count
                }
            }
            return message;
        }
    }

    private static Registry<String, MessageSet> killMessageSets = new Registry<>();

    public static final MessageSet defaultMessage = new MessageSet(
            "Default", // TODO
            "#v#§7 was killed by #k#§7.",
            "#v#§7 was knocked into the void by #k#§7.",
            "#v#§7 was knocked off a cliff by #k#§7.",
            "#v#§7 was shot by #k#§7.",
            "#v#§7 was killed by #k#'s Dream Defender.",
            "#v#§7's Bed was destroyed by #k#§7."
    );
}
