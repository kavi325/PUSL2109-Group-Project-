package com.circularloop.analytics.service;

import com.circularloop.analytics.dto.DailyActivityDto;
import com.circularloop.analytics.dto.MaterialSummaryDto;
import com.circularloop.analytics.dto.OverviewResponse;
import com.circularloop.analytics.dto.RatesResponse;
import com.circularloop.analytics.dto.SaveSnapshotRequest;
import com.circularloop.analytics.model.SummarySnapshot;
import java.util.List;
import org.springframework.data.domain.Page;

public interface SummaryService {

    Page<SummarySnapshot> getSnapshots(int page, int size);

    SummarySnapshot getSnapshotById(Long id);

    OverviewResponse getOverview();

    RatesResponse getRates();

    List<MaterialSummaryDto> getMaterials();

    List<DailyActivityDto> getRecentActivity(int days);

    SummarySnapshot saveSnapshot(SaveSnapshotRequest request);
}
