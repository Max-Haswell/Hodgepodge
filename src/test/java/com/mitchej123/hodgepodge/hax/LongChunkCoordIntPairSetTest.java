package com.mitchej123.hodgepodge.hax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import net.minecraft.world.ChunkCoordIntPair;

import org.junit.jupiter.api.Test;

class LongChunkCoordIntPairSetTest {

    private static ChunkCoordIntPair pair(int x, int z) {
        return new ChunkCoordIntPair(x, z);
    }

    private static LongChunkCoordIntPairSet newSet() {
        final LongChunkCoordIntPairSet set = new LongChunkCoordIntPairSet();
        set.add(pair(1, 2));
        set.add(pair(-3, 4));
        return set;
    }

    @Test
    void containsAllChecksPairsNotPackedLongs() {
        final LongChunkCoordIntPairSet set = newSet();
        assertTrue(set.containsAll(Arrays.asList(pair(1, 2))));
        assertTrue(set.containsAll(Arrays.asList(pair(1, 2), pair(-3, 4))));
        assertTrue(set.containsAll(new HashSet<ChunkCoordIntPair>()));
        assertFalse(set.containsAll(Arrays.asList(pair(9, 9))));
        assertFalse(set.containsAll(Arrays.asList(pair(1, 2), pair(9, 9))));
    }

    @Test
    void typedToArrayResizesAndTerminates() {
        final LongChunkCoordIntPairSet set = newSet();
        final ChunkCoordIntPair[] exact = set.toArray(new ChunkCoordIntPair[0]);
        assertEquals(2, exact.length);
        assertEquals(
                new HashSet<ChunkCoordIntPair>(Arrays.asList(exact)),
                new HashSet<ChunkCoordIntPair>(Arrays.asList(pair(1, 2), pair(-3, 4))));

        final ChunkCoordIntPair[] oversized = set.toArray(new ChunkCoordIntPair[5]);
        assertNull(oversized[2]);
    }

    @Test
    void equalityAndHashCodeFollowTheSetContract() {
        final LongChunkCoordIntPairSet set = newSet();
        final Set<ChunkCoordIntPair> reference = new HashSet<ChunkCoordIntPair>(Arrays.asList(pair(-3, 4), pair(1, 2)));
        assertEquals(reference, set);
        assertEquals(set, reference);
        assertEquals(reference.hashCode(), set.hashCode());
        assertFalse(set.equals(Arrays.asList(pair(1, 2), pair(-3, 4))));
    }

    @Test
    void iteratorRemoveRemovesTheLastReturnedPair() {
        final LongChunkCoordIntPairSet set = newSet();
        final Iterator<ChunkCoordIntPair> iterator = set.iterator();
        iterator.next();
        iterator.remove();
        assertEquals(1, set.size());
        assertThrows(IllegalStateException.class, iterator::remove);
    }
}
