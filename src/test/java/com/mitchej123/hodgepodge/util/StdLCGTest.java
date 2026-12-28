package com.mitchej123.hodgepodge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;

import org.junit.jupiter.api.Test;

class StdLCGTest {

    @Test
    void setSeedRestartsTheConstructorSequence() {
        final StdLCG reseeded = new StdLCG();
        reseeded.setSeed(42L);
        final StdLCG constructed = new StdLCG(42L);
        for (int i = 0; i < 100; i++) {
            assertEquals(constructed.nextLong(), reseeded.nextLong());
        }
    }

    @Test
    void sequenceMatchesJavaUtilRandom() {
        final StdLCG lcg = new StdLCG(123456789L);
        final Random reference = new Random(123456789L);
        for (int i = 0; i < 100; i++) {
            assertEquals(reference.nextLong(), lcg.nextLong());
        }
    }

    @Test
    void reseedingAfterUseRestartsFromTheSamePoint() {
        final StdLCG lcg = new StdLCG(7L);
        final long first = lcg.nextLong();
        lcg.nextLong();
        lcg.setSeed(7L);
        assertEquals(first, lcg.nextLong());
    }
}
