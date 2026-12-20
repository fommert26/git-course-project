package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {
    @TempDir Path directory;
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test void listWithLimitReturnsLastEntriesInOrder() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second", "third"), StandardCharsets.UTF_8);
        Journal journal = new Journal(file, clock);
        assertEquals(List.of("second", "third"), journal.list(2));
    }

    @Test void listWithLimitGreaterThanSizeReturnsAllEntries() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second", "third"), StandardCharsets.UTF_8);
        Journal journal = new Journal(file, clock);
        assertEquals(List.of("first", "second", "third"), journal.list(5));
    }

    @Test void emptyOrMissingJournalReturnsEmptyList() throws Exception {
        Path file = directory.resolve("journal.txt");
        Journal journal = new Journal(file, clock);
        assertTrue(journal.list(3).isEmpty());
        Files.write(file, List.of(), StandardCharsets.UTF_8);
        assertTrue(journal.list(3).isEmpty());
    }

    @Test void listWithLimitDoesNotModifyOrCreateJournal() throws Exception {
        Path file = directory.resolve("journal.txt");
        List<String> lines = List.of("first", "second");
        Files.write(file, lines, StandardCharsets.UTF_8);
        byte[] before = Files.readAllBytes(file);
        Journal journal = new Journal(file, clock);
        assertEquals(List.of("second"), journal.list(1));
        assertArrayEquals(before, Files.readAllBytes(file));

        Path missing = directory.resolve("missing.txt");
        assertTrue(new Journal(missing, clock).list(2).isEmpty());
        assertFalse(Files.exists(missing));
    }

    @Test void nonPositiveLimitIsRejected() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first"), StandardCharsets.UTF_8);
        Journal journal = new Journal(file, clock);
        assertThrows(IllegalArgumentException.class, () -> journal.list(0));
        assertThrows(IllegalArgumentException.class, () -> journal.list(-1));
    }
}
