package com.mitchej123.hodgepodge.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class PathSanitizerTest {

    private static String repeat(String text, int times) {
        final StringBuilder result = new StringBuilder(text.length() * times);
        for (int i = 0; i < times; i++) {
            result.append(text);
        }
        return result.toString();
    }

    private static int utf8Length(String text) {
        return text.getBytes(StandardCharsets.UTF_8).length;
    }

    @Test
    void truncatesLongAsciiNameToTheByteLimit() {
        final String sanitized = PathSanitizer.sanitizePortableFileName(repeat("a", 300));
        assertEquals(255, utf8Length(sanitized));
    }

    @Test
    void truncationDoesNotSplitMultibyteCharacters() {
        // 200 two-byte characters = 400 UTF-8 bytes; only whole characters may survive.
        final String sanitized = PathSanitizer.sanitizePortableFileName(repeat("\u00E9", 200));
        assertEquals(254, utf8Length(sanitized));
        assertEquals(127, sanitized.length());
    }

    @Test
    void truncationDoesNotSplitSurrogatePairs() {
        // 100 four-byte emoji = 400 UTF-8 bytes.
        final String sanitized = PathSanitizer.sanitizePortableFileName(repeat("\uD83D\uDE00", 100));
        assertEquals(252, utf8Length(sanitized));
        assertEquals(63, sanitized.codePointCount(0, sanitized.length()));
    }

    @Test
    void keepsExtensionWhileTruncatingTheBaseName() {
        final String sanitized = PathSanitizer.sanitizePortableFileName(repeat("b", 300) + ".txt");
        assertTrue(sanitized.endsWith(".txt"));
        assertEquals(255, utf8Length(sanitized));
    }

    @Test
    void shortNamesAreUnchanged() {
        assertEquals("world-1234.txt", PathSanitizer.sanitizePortableFileName("world-1234.txt"));
    }
}
