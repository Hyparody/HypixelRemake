package net.hypixel.util.collections.pairs;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Triplet<A, B, C> {
    private final A a;
    private final B b;
    private final C c;
}
