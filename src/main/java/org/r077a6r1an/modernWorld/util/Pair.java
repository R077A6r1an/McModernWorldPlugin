package org.r077a6r1an.modernWorld.util;

public class Pair<A, B> {
    public A first = null;
    public B second = null;

    public Pair(A first, B second) {
        this.first = first;
        this.second = second;
    }

    public Pair() {
    }

    public Pair<A, B> setFirst(A first) {
        this.first = first;
        return this;
    }

    public Pair<A, B> setSecond(B second) {
        this.second = second;
        return this;
    }

    public Pair<B, A> reverse() {
        return new Pair<B, A>().setFirst(this.second).setSecond(this.first);
    }
}
