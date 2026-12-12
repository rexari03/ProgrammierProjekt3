package de.gatekeeper.service;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.LeaderboardEntry;
import de.gatekeeper.repository.FileLeaderboardRepository;
import de.gatekeeper.repository.LeaderboardRepository;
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

class LeaderboardServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void returnsEmptyListWhenFileIsMissing() throws IOException {
        FileLeaderboardRepository repository = new FileLeaderboardRepository(tempDir);
        LeaderboardService service = new LeaderboardService(repository);

        assertTrue(repository.load(GameStage.OBERLIGA).isEmpty());
        assertTrue(service.getEntries(GameStage.OBERLIGA).isEmpty());
    }

    @Test
    void skipsCorruptLinesAndNegativeScoresWhenLoading() throws IOException {
        Path file = tempDir.resolve("leaderboard_regionalliga.tsv");
        Files.writeString(file, String.join("\n",
                "",
                "   ",
                "invalid_without_tab",
                "too\tmany\t100",
                "   \t50",
                "Clara\tnotanumber",
                "Negative\t-10",
                "Berta\t40",
                "Anton\t80"
        ), StandardCharsets.UTF_8);

        LeaderboardService service = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        List<LeaderboardEntry> entries = service.getEntries(GameStage.REGIONALLIGA);

        assertEquals(List.of(
                new LeaderboardEntry("Anton", 80),
                new LeaderboardEntry("Berta", 40)
        ), entries);
    }

    @Test
    void sortsDescendingByScoreThenNameAndCapsAtTopTen() {
        LeaderboardService service = new LeaderboardService(new FileLeaderboardRepository(tempDir));

        service.addEntry(GameStage.BUNDESLIGA, "Zoe", 50);
        service.addEntry(GameStage.BUNDESLIGA, "Anna", 50);
        for (int i = 1; i <= 10; i++) {
            service.addEntry(GameStage.BUNDESLIGA, "Player" + i, i * 10);
        }

        List<LeaderboardEntry> entries = service.getEntries(GameStage.BUNDESLIGA);
        assertEquals(LeaderboardService.MAX_ENTRIES, entries.size());
        assertEquals(new LeaderboardEntry("Player10", 100), entries.getFirst());
        assertEquals(new LeaderboardEntry("Anna", 50), entries.get(5));
        assertEquals(new LeaderboardEntry("Player5", 50), entries.get(6));
        assertEquals(new LeaderboardEntry("Zoe", 50), entries.get(7));
        assertEquals(new LeaderboardEntry("Player3", 30), entries.getLast());
        assertThrows(UnsupportedOperationException.class, () -> entries.add(new LeaderboardEntry("X", 1)));
    }

    @Test
    void checksQualificationCorrectlyForEmptyPartialAndFullBoards() {
        LeaderboardService service = new LeaderboardService(new FileLeaderboardRepository(tempDir));

        assertFalse(service.isQualified(GameStage.OBERLIGA, 0));
        assertFalse(service.isQualified(GameStage.OBERLIGA, -5));
        assertTrue(service.isQualified(GameStage.OBERLIGA, 10));

        for (int i = 1; i <= LeaderboardService.MAX_ENTRIES; i++) {
            service.addEntry(GameStage.OBERLIGA, "Fan" + i, i * 10);
        }

        assertFalse(service.isQualified(GameStage.OBERLIGA, 10));
        assertTrue(service.isQualified(GameStage.OBERLIGA, 11));
        assertFalse(service.isQualified(GameStage.OBERLIGA, 0));
    }

    @Test
    void persistsEntriesAcrossRepositoryAndServiceInstancesPerStage() {
        LeaderboardService writer = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        List<LeaderboardEntry> returned = writer.addEntry(GameStage.OBERLIGA, "  Jürgen\tMüller\n ", 90);
        writer.addEntry(GameStage.REGIONALLIGA, "Lea", 60);

        assertEquals(List.of(new LeaderboardEntry("Jürgen Müller", 90)), returned);

        LeaderboardService reader = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        assertEquals(List.of(new LeaderboardEntry("Jürgen Müller", 90)), reader.getEntries(GameStage.OBERLIGA));
        assertEquals(List.of(new LeaderboardEntry("Lea", 60)), reader.getEntries(GameStage.REGIONALLIGA));
        assertTrue(reader.getEntries(GameStage.BUNDESLIGA).isEmpty());
        assertTrue(Files.exists(tempDir.resolve("leaderboard_oberliga.tsv")));
    }

    @Test
    void rejectsBlankNamesAndReturnsEmptyListOnRepositoryReadError() {
        LeaderboardRepository failingRepo = new LeaderboardRepository() {
            @Override
            public List<LeaderboardEntry> load(GameStage stage) throws IOException {
                throw new IOException("disk error");
            }

            @Override
            public void save(GameStage stage, List<LeaderboardEntry> entries) {
            }
        };

        LeaderboardService failingService = new LeaderboardService(failingRepo);
        assertTrue(failingService.getEntries(GameStage.OBERLIGA).isEmpty());

        LeaderboardService service = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        assertThrows(IllegalArgumentException.class, () -> service.addEntry(GameStage.OBERLIGA, null, 20));
        assertThrows(IllegalArgumentException.class, () -> service.addEntry(GameStage.OBERLIGA, " \t\n ", 20));
    }
}
