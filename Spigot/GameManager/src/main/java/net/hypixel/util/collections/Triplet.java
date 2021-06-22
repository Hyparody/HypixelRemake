package net.hypixel.util.collections;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Triplet<A, B, C> {
    private A a;
    private B b;
    private C c;
}
