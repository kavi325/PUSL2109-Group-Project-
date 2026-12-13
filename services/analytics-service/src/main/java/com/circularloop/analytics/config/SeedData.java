package com.circularloop.analytics.config;

import com.circularloop.analytics.model.SummarySnapshot;
import com.circularloop.analytics.repository.SummarySnapshotRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedData implements CommandLineRunner {

    private final SummarySnapshotRepository repository;

    public SeedData(SummarySnapshotRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        repository.saveAll(List.of(
            createSnapshot(2, 0, 0, 0, 0, 0, 0.0, 0.0, "Initial devices added", now.minusDays(4)),
            createSnapshot(3, 1, 0, 0, 1, 0, 0.0, 0.0, "Phone donated and laptop assessed", now.minusDays(3)),
            createSnapshot(4, 1, 1, 0, 1, 0, 0.6, 0.54, "First laptop repair finished", now.minusDays(2)),
            createSnapshot(5, 1, 1, 1, 2, 0, 1.35, 1.08, "Parts harvested from dead phone", now.minusDays(1)),
            createSnapshot(5, 1, 1, 1, 2, 1, 1.70, 1.08, "Dell laptop shell recycled", now)
        ));
    }

    private SummarySnapshot createSnapshot(int registered, int donated, int repaired,
                                           int refurbished, int harvested, int recycled,
                                           double receivedKg, double recoveredKg,
                                           String note, LocalDateTime timestamp) {
        SummarySnapshot snapshot = new SummarySnapshot();
        snapshot.setRegisteredCount(registered);
        snapshot.setDonatedCount(donated);
        snapshot.setRepairedCount(repaired);
        snapshot.setRefurbishedCount(refurbished);
        snapshot.setHarvestedCount(harvested);
        snapshot.setRecycledCount(recycled);
        snapshot.setReceivedKg(receivedKg);
        snapshot.setRecoveredKg(recoveredKg);
        snapshot.setNote(note);
        snapshot.setCreatedAt(timestamp);
        return snapshot;
    }
}
