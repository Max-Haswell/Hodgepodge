package com.mitchej123.hodgepodge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class XSTRTest {

    @Test
    void zeroSeedIsNotStuckAtZero() {
        final XSTR random = new XSTR(0L);
        boolean anyNonZero = false;
        for (int i = 0; i < 100; i++) {
            anyNonZero |= random.nextInt() != 0;
        }
        assertTrue(anyNonZero);
    }

    @Test
    void zeroSeedInConstructorAndSetSeedAgree() {
        final XSTR constructed = new XSTR(0L);
        final XSTR reseeded = new XSTR(1L);
        reseeded.setSeed(0L);
        for (int i = 0; i < 100; i++) {
            assertEquals(constructed.nextLong(), reseeded.nextLong());
        }
    }

    @Test
    void boundedNextIntRejectsNonPositiveBounds() {
        final XSTR random = new XSTR(1L);
        assertThrows(IllegalArgumentException.class, () -> random.nextInt(0));
        assertThrows(IllegalArgumentException.class, () -> random.nextInt(-3));
    }

    @Test
    void boundedNextIntStaysInRange() {
        final XSTR random = new XSTR(99L);
        for (int i = 0; i < 1000; i++) {
            final int value = random.nextInt(7);
            assertTrue(value >= 0 && value < 7);
        }
    }

    @Test
    void setSeedDropsTheCachedGaussian() {
        final XSTR random = new XSTR(123L);
        final double first = random.nextGaussian();
        random.setSeed(123L);
        assertEquals(first, random.nextGaussian(), 0.0);
    }

    @Test
    void cloneCopiesTheCachedGaussian() {
        final XSTR random = new XSTR(123L);
        random.nextGaussian();
        final XSTR copy = random.clone();
        for (int i = 0; i < 100; i++) {
            assertEquals(random.nextGaussian(), copy.nextGaussian(), 0.0);
            assertEquals(random.nextLong(), copy.nextLong());
        }
    }
}
