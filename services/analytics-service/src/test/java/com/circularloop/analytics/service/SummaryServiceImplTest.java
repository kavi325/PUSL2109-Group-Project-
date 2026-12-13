package com.circularloop.analytics.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.circularloop.analytics.client.MetricCollector;
import com.circularloop.analytics.client.UpstreamDataClient;
import com.circularloop.analytics.dto.OverviewResponse;
import com.circularloop.analytics.dto.RatesResponse;
import com.circularloop.analytics.dto.SaveSnapshotRequest;
import com.circularloop.analytics.exception.SnapshotNotFoundException;
import com.circularloop.analytics.model.SummarySnapshot;
import com.circularloop.analytics.repository.SummarySnapshotRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SummaryServiceImplTest {

    @Mock
    private SummarySnapshotRepository repository;

    @Mock
    private UpstreamDataClient upstreamClient;

    private SummaryServiceImpl summaryService;

    @BeforeEach
    void setUp() {
        summaryService = new SummaryServiceImpl(repository, upstreamClient);
    }

    @Test
    void overviewFallsBackToLatestSnapshotWhenServicesOffline() {
        SummarySnapshot saved = new SummarySnapshot();
        saved.setRegisteredCount(5);
        saved.setDonatedCount(1);
        saved.setRepairedCount(1);
        saved.setRefurbishedCount(1);
        saved.setHarvestedCount(2);
        saved.setRecycledCount(1);
        saved.setCreatedAt(LocalDateTime.now());

        when(repository.findTopByOrderByCreatedAtDesc()).thenReturn(Optional.of(saved));
        when(upstreamClient.getCollectors()).thenReturn(List.of());

        OverviewResponse result = summaryService.getOverview();

        assertEquals(5, result.getRegistered());
        assertEquals(2, result.getHarvested());
        assertEquals(1, result.getRecycled());
        assertFalse(result.isLiveData());
    }

    @Test
    void overviewUsesLiveCollectorCountWhenAvailable() {
        SummarySnapshot saved = new SummarySnapshot();
        saved.setRegisteredCount(5);

        MetricCollector liveDeviceCollector = new MetricCollector() {
            @Override
            public String category() {
                return "registered";
            }

            @Override
            public Optional<Integer> fetchCount() {
                return Optional.of(8);
            }
        };

        when(repository.findTopByOrderByCreatedAtDesc()).thenReturn(Optional.of(saved));
        when(upstreamClient.getCollectors()).thenReturn(List.of(liveDeviceCollector));

        OverviewResponse result = summaryService.getOverview();

        assertEquals(8, result.getRegistered());
        assertTrue(result.isLiveData());
    }

    @Test
    void ratesCalculatesReuseAndRecoveryPercentages() {
        SummarySnapshot saved = new SummarySnapshot();
        saved.setRegisteredCount(5);
        saved.setDonatedCount(1);
        saved.setRepairedCount(1);
        saved.setRefurbishedCount(1);
        saved.setHarvestedCount(2);
        saved.setRecycledCount(1);

        when(repository.findTopByOrderByCreatedAtDesc()).thenReturn(Optional.of(saved));
        when(upstreamClient.getCollectors()).thenReturn(List.of());
        when(upstreamClient.fetchMaterials()).thenReturn(Optional.empty());

        RatesResponse rates = summaryService.getRates();

        assertEquals(5, rates.getReusedDevices());
        assertEquals(1, rates.getRecycledDevices());
        assertEquals(83.3, rates.getReuseRatePercent());
        assertTrue(rates.getMaterialRecoveryPercent() > 60.0);
    }

    @Test
    void saveSnapshotRejectsRecoveredWeightAboveReceivedWeight() {
        SummarySnapshot saved = new SummarySnapshot();
        when(repository.findTopByOrderByCreatedAtDesc()).thenReturn(Optional.of(saved));
        when(upstreamClient.getCollectors()).thenReturn(List.of());
        when(upstreamClient.fetchMaterials()).thenReturn(Optional.empty());

        SaveSnapshotRequest invalid = new SaveSnapshotRequest();
        invalid.setReceivedKg(1.0);
        invalid.setRecoveredKg(2.5);

        assertThrows(IllegalArgumentException.class, () -> summaryService.saveSnapshot(invalid));
    }

    @Test
    void saveSnapshotPersistsValidCounts() {
        SummarySnapshot saved = new SummarySnapshot();
        saved.setRegisteredCount(5);
        when(repository.findTopByOrderByCreatedAtDesc()).thenReturn(Optional.of(saved));
        when(upstreamClient.getCollectors()).thenReturn(List.of());
        when(upstreamClient.fetchMaterials()).thenReturn(Optional.empty());
        when(repository.save(any(SummarySnapshot.class))).thenAnswer(inv -> inv.getArgument(0));

        SaveSnapshotRequest req = new SaveSnapshotRequest();
        req.setNote("Before laptop demo");
        req.setRegisteredCount(6);

        SummarySnapshot created = summaryService.saveSnapshot(req);
        assertEquals(6, created.getRegisteredCount());
        assertEquals("Before laptop demo", created.getNote());
    }

    @Test
    void activityRejectsOutOfRangeDays() {
        assertThrows(IllegalArgumentException.class, () -> summaryService.getRecentActivity(0));
        assertThrows(IllegalArgumentException.class, () -> summaryService.getRecentActivity(45));
    }

    @Test
    void getSnapshotByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(SnapshotNotFoundException.class, () -> summaryService.getSnapshotById(99L));
    }
}
