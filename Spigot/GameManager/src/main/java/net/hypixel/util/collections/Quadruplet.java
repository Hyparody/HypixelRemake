package net.hypixel.util.collections;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Quadruplet<A, B, C, D> {
    private A a;
    private B b;
    private C c;
    private D d;
}
