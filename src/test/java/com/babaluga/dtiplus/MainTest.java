package com.babaluga.dtiplus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @Test
    void mainClassExists() throws ClassNotFoundException {
        assertTrue(Class.forName("com.babaluga.dtiplus.Main") != null);
    }
}
