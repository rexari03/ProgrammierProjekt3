package de.gatekeeper.repository;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.LeaderboardEntry;

import java.io.IOException;
import java.util.List;

public interface LeaderboardRepository {
    List<LeaderboardEntry> load(GameStage stage) throws IOException;

    void save(GameStage stage, List<LeaderboardEntry> entries) throws IOException;
}
