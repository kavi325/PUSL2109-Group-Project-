package com.circularloop.analytics.service;

import com.circularloop.analytics.client.MetricCollector;
import com.circularloop.analytics.client.UpstreamDataClient;
import com.circularloop.analytics.dto.DailyActivityDto;
import com.circularloop.analytics.dto.MaterialSummaryDto;
import com.circularloop.analytics.dto.OverviewResponse;
import com.circularloop.analytics.dto.RatesResponse;
import com.circularloop.analytics.dto.SaveSnapshotRequest;
import com.circularloop.analytics.exception.SnapshotNotFoundException;
import com.circularloop.analytics.model.SummarySnapshot;
import com.circularloop.analytics.repository.SummarySnapshotRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class SummaryServiceImpl implements SummaryService {

    private final SummarySnapshotRepository repository;
    private final UpstreamDataClient upstreamClient;

    public SummaryServiceImpl(SummarySnapshotRepository repository, UpstreamDataClient upstreamClient) {
        this.repository = repository;
        this.upstreamClient = upstreamClient;
    }

    @Override
    public Page<SummarySnapshot> getSnapshots(int page, int size) {
        if (page < 0 || size <= 0 || size > 100) {
            throw new IllegalArgumentException("Page must be 0 or greater and size must be between 1 and 100");
        }
        return repository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Override
    public SummarySnapshot getSnapshotById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new SnapshotNotFoundException("Snapshot not found with id " + id));
    }

    @Override
    public OverviewResponse getOverview() {
        Optional<SummarySnapshot> latestOpt = repository.findTopByOrderByCreatedAtDesc();
        SummarySnapshot fallback = latestOpt.orElseGet(SummarySnapshot::new);

        Map<String, Integer> liveCounts = new HashMap<>();
        for (MetricCollector collector : upstreamClient.getCollectors()) {
            collector.fetchCount().ifPresent(count -> liveCounts.put(collector.category(), count));
        }

        boolean anyLive = !liveCounts.isEmpty();

        int registered = liveCounts.getOrDefault("registered", fallback.getRegisteredCount());
        int donated = liveCounts.getOrDefault("donated", fallback.getDonatedCount());
        int repaired = liveCounts.getOrDefault("repaired", fallback.getRepairedCount());
        int refurbished = fallback.getRefurbishedCount();
        int harvested = liveCounts.getOrDefault("harvested", fallback.getHarvestedCount());
        int recycled = liveCounts.getOrDefault("recycled", fallback.getRecycledCount());

        return new OverviewResponse(
            registered,
            donated,
            repaired,
            refurbished,
            harvested,
            recycled,
            anyLive,
            fallback.getCreatedAt()
        );
    }

    @Override
    public RatesResponse getRates() {
        OverviewResponse overview = getOverview();
        SummarySnapshot fallback = repository.findTopByOrderByCreatedAtDesc().orElseGet(SummarySnapshot::new);

        int reused = overview.getDonated() + overview.getRepaired()
                + overview.getRefurbished() + overview.getHarvested();
        int recycled = overview.getRecycled();
        int totalOutcomes = reused + recycled;
        int totalDevices = Math.max(overview.getRegistered(), totalOutcomes);

        double reusePercent = totalOutcomes > 0 ? roundOne((reused * 100.0) / totalOutcomes) : 0.0;
        double recyclePercent = totalOutcomes > 0 ? roundOne((recycled * 100.0) / totalOutcomes) : 0.0;

        double receivedKg = fallback.getReceivedKg();
        double recoveredKg = fallback.getRecoveredKg();
        List<MaterialSummaryDto> materials = getMaterials();
        if (!materials.isEmpty()) {
            receivedKg = materials.stream().mapToDouble(MaterialSummaryDto::getReceivedKg).sum();
            recoveredKg = materials.stream().mapToDouble(MaterialSummaryDto::getRecoveredKg).sum();
        }

        double recoveryPercent = receivedKg > 0 ? roundOne((recoveredKg * 100.0) / receivedKg) : 0.0;

        return new RatesResponse(
            totalDevices,
            reused,
            recycled,
            reusePercent,
            recyclePercent,
            recoveryPercent
        );
    }

    @Override
    public List<MaterialSummaryDto> getMaterials() {
        Optional<List<MaterialSummaryDto>> liveMaterials = upstreamClient.fetchMaterials();
        if (liveMaterials.isPresent()) {
            return liveMaterials.get();
        }

        return List.of(
            new MaterialSummaryDto("Metals", 0.60, 0.54),
            new MaterialSummaryDto("Plastics", 0.45, 0.30),
            new MaterialSummaryDto("Glass", 0.05, 0.04),
            new MaterialSummaryDto("Circuit Boards", 0.25, 0.20),
            new MaterialSummaryDto("Batteries", 0.35, 0.00)
        );
    }

    @Override
    public List<DailyActivityDto> getRecentActivity(int days) {
        if (days < 1 || days > 30) {
            throw new IllegalArgumentException("Days parameter must be between 1 and 30");
        }

        Optional<List<DailyActivityDto>> liveActivity = upstreamClient.fetchPassportActivity();
        if (liveActivity.isPresent() && !liveActivity.get().isEmpty()) {
            List<DailyActivityDto> items = liveActivity.get();
            return items.size() > days ? items.subList(0, days) : items;
        }

        List<SummarySnapshot> snapshots = repository.findAllByOrderByCreatedAtDesc();
        List<DailyActivityDto> fallbackActivity = new ArrayList<>();
        for (int i = 0; i < snapshots.size() && i < days; i++) {
            SummarySnapshot snap = snapshots.get(i);
            String dateLabel = snap.getCreatedAt() != null
                    ? snap.getCreatedAt().toLocalDate().toString()
                    : LocalDate.now().minusDays(i).toString();
            int events = snap.getRegisteredCount() + snap.getDonatedCount()
                    + snap.getRepairedCount() + snap.getHarvestedCount() + snap.getRecycledCount();
            String note = snap.getNote() != null ? snap.getNote() : "System totals updated";
            fallbackActivity.add(new DailyActivityDto(dateLabel, Math.max(events, 1), note));
        }
        return fallbackActivity;
    }

    @Override
    public SummarySnapshot saveSnapshot(SaveSnapshotRequest request) {
        OverviewResponse current = getOverview();
        List<MaterialSummaryDto> materials = getMaterials();
        double totalReceived = roundTwo(materials.stream().mapToDouble(MaterialSummaryDto::getReceivedKg).sum());
        double totalRecovered = roundTwo(materials.stream().mapToDouble(MaterialSummaryDto::getRecoveredKg).sum());

        SummarySnapshot snapshot = new SummarySnapshot();
        snapshot.setRegisteredCount(pickCount(request != null ? request.getRegisteredCount() : null, current.getRegistered()));
        snapshot.setDonatedCount(pickCount(request != null ? request.getDonatedCount() : null, current.getDonated()));
        snapshot.setRepairedCount(pickCount(request != null ? request.getRepairedCount() : null, current.getRepaired()));
        snapshot.setRefurbishedCount(pickCount(request != null ? request.getRefurbishedCount() : null, current.getRefurbished()));
        snapshot.setHarvestedCount(pickCount(request != null ? request.getHarvestedCount() : null, current.getHarvested()));
        snapshot.setRecycledCount(pickCount(request != null ? request.getRecycledCount() : null, current.getRecycled()));

        double recKg = request != null && request.getReceivedKg() != null ? request.getReceivedKg() : totalReceived;
        double covKg = request != null && request.getRecoveredKg() != null ? request.getRecoveredKg() : totalRecovered;
        if (recKg < 0 || covKg < 0 || covKg > recKg) {
            throw new IllegalArgumentException("Recovered weight cannot be negative or greater than received weight");
        }

        snapshot.setReceivedKg(recKg);
        snapshot.setRecoveredKg(covKg);

        String note = request != null && request.getNote() != null && !request.getNote().isBlank()
                ? request.getNote().trim()
                : "Manual dashboard snapshot";
        snapshot.setNote(note);

        return repository.save(snapshot);
    }

    private int pickCount(Integer overrideValue, int defaultValue) {
        if (overrideValue == null) {
            return defaultValue;
        }
        if (overrideValue < 0) {
            throw new IllegalArgumentException("Snapshot counts cannot be negative");
        }
        return overrideValue;
    }

    private double roundOne(double val) {
        return Math.round(val * 10.0) / 10.0;
    }

    private double roundTwo(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
