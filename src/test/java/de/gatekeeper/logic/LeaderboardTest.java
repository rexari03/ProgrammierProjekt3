package de.gatekeeper.logic;

import de.gatekeeper.logic.Leaderboard.Entry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardTest {
    @TempDir
    Path tempDir;

    @Test
    void returnsEmptyListWhenMissingAndSkipsCorruptOrNegativeLines() throws IOException {
        Leaderboard board = new Leaderboard(tempDir);
        assertTrue(board.getEntries(GameStage.OBERLIGA).isEmpty());

        Path file = tempDir.resolve("leaderboard_regionalliga.tsv");
        Files.writeString(file, String.join("\n",
                "", "   ", "invalid", "too\tmany\t100", "   \t50",
                "Clara\tnotanumber", "Neg\t-10", "Berta\t40", "Anton\t80"), StandardCharsets.UTF_8);

        assertEquals(List.of(new Entry("Anton", 80), new Entry("Berta", 40)),
                board.getEntries(GameStage.REGIONALLIGA));
    }

    @Test
    void sortsDescendingThenByNameCapsAtTopTenAndChecksQualification() {
        Leaderboard board = new Leaderboard(tempDir);
        assertFalse(board.isQualified(GameStage.BUNDESLIGA, 0));
        assertFalse(board.isQualified(GameStage.BUNDESLIGA, -5));
        assertTrue(board.isQualified(GameStage.BUNDESLIGA, 10));

        board.addEntry(GameStage.BUNDESLIGA, "Zoe", 50);
        board.addEntry(GameStage.BUNDESLIGA, "Anna", 50);
        for (int i = 1; i <= 10; i++) {
            board.addEntry(GameStage.BUNDESLIGA, "Player" + i, i * 10);
        }

        List<Entry> entries = board.getEntries(GameStage.BUNDESLIGA);
        assertEquals(Leaderboard.MAX_ENTRIES, entries.size());
        assertEquals(new Entry("Player10", 100), entries.getFirst());
        assertEquals(new Entry("Anna", 50), entries.get(5));
        assertEquals(new Entry("Player5", 50), entries.get(6));
        assertEquals(new Entry("Zoe", 50), entries.get(7));
        assertEquals(new Entry("Player3", 30), entries.getLast());
        assertFalse(board.isQualified(GameStage.BUNDESLIGA, 30));
        assertTrue(board.isQualified(GameStage.BUNDESLIGA, 31));
        assertThrows(UnsupportedOperationException.class, () -> entries.add(new Entry("X", 1)));
    }

    @Test
    void persistsPerStageSanitizesNamesAndRejectsInvalidInputs() {
        Leaderboard writer = new Leaderboard(tempDir);
        List<Entry> saved = writer.addEntry(GameStage.OBERLIGA, "  Jürgen\tMüller\n ", 90);
        writer.addEntry(GameStage.REGIONALLIGA, "Lea", 60);

        assertEquals(List.of(new Entry("Jürgen Müller", 90)), saved);
        Leaderboard reader = new Leaderboard(tempDir);
        assertEquals(List.of(new Entry("Jürgen Müller", 90)), reader.getEntries(GameStage.OBERLIGA));
        assertEquals(List.of(new Entry("Lea", 60)), reader.getEntries(GameStage.REGIONALLIGA));
        assertTrue(reader.getEntries(GameStage.BUNDESLIGA).isEmpty());
        assertTrue(Files.exists(tempDir.resolve("leaderboard_oberliga.tsv")));

        assertThrows(IllegalArgumentException.class, () -> writer.addEntry(GameStage.OBERLIGA, null, 10));
        assertThrows(IllegalArgumentException.class, () -> writer.addEntry(GameStage.OBERLIGA, " \t\n ", 10));
        assertThrows(IllegalArgumentException.class, () -> writer.addEntry(GameStage.OBERLIGA, "Max", -1));
    }
}
