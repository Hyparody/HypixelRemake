package net.hypixel.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

@Getter
@AllArgsConstructor
public class Pair<L, R> implements JsonMetaSerializable {
    private L left;
    private R right;

    public Pair(JsonMeta meta) {
        this.left = meta.get("left");
        this.right = meta.get("right");
    }

    @Override
    public JsonMeta serialize() {
        return new JsonMeta()
                .set("left", this.left)
                .set("right", this.right);
    }
}
