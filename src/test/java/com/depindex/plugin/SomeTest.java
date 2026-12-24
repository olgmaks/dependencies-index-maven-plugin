package com.depindex.plugin;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class SomeTest {

    @Test
    public void testSomething() {
        System.out.println("Hello World");
    }

    @Test
    public void testThrow() {
        throw new RuntimeException("Something went wrong");
    }

    @Test
    public void testThrow1() {
        throw new IllegalArgumentException("Something went wrong");
    }

    @Test
    public void testThrow2() {
        throw new IllegalStateException("Something went wrong");
    }
}
