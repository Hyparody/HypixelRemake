package net.hypixel.util.collections.pairs;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;

import java.util.Objects;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class Pair<A, B> implements GravSerializable {
    private final A left;
    private final B right;

    public Pair(GravSerializer ser) {
        this.left = ser.readObject();
        this.right = ser.readObject();
    }

    @Override
    public void serialize(GravSerializer serializer) {
        serializer.writeObject(left);
        serializer.writeObject(right);
    }
}
