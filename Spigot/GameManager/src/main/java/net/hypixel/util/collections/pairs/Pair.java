package net.hypixel.util.collections.pairs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.ultragrav.serializer.GravSerializable;
import net.ultragrav.serializer.GravSerializer;

@Getter
@AllArgsConstructor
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Pair<?, ?> pair = (Pair<?, ?>) o;

        if (left != null ? !left.equals(pair.left) : pair.left != null) return false;
        return right != null ? right.equals(pair.right) : pair.right == null;
    }

    @Override
    public int hashCode() {
        int result = left != null ? left.hashCode() : 0;
        result = 31 * result + (right != null ? right.hashCode() : 0);
        return result;
    }
}
