package com.circularloop.analytics.controller;

import com.circularloop.analytics.dto.DailyActivityDto;
import com.circularloop.analytics.dto.MaterialSummaryDto;
import com.circularloop.analytics.dto.OverviewResponse;
import com.circularloop.analytics.dto.RatesResponse;
import com.circularloop.analytics.dto.SaveSnapshotRequest;
import com.circularloop.analytics.model.SummarySnapshot;
import com.circularloop.analytics.service.SummaryService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/summaries")
@CrossOrigin(origins = "*")
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping
    public ResponseEntity<Page<SummarySnapshot>> getSnapshots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(summaryService.getSnapshots(page, size));
    }

    @GetMapping("/overview")
    public ResponseEntity<OverviewResponse> getOverview() {
        return ResponseEntity.ok(summaryService.getOverview());
    }

    @GetMapping("/rates")
    public ResponseEntity<RatesResponse> getRates() {
        return ResponseEntity.ok(summaryService.getRates());
    }

    @GetMapping("/materials")
    public ResponseEntity<List<MaterialSummaryDto>> getMaterials() {
        return ResponseEntity.ok(summaryService.getMaterials());
    }

    @GetMapping("/activity")
    public ResponseEntity<List<DailyActivityDto>> getActivity(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(summaryService.getRecentActivity(days));
    }

    @PostMapping("/snapshots")
    public ResponseEntity<SummarySnapshot> saveSnapshot(
            @RequestBody(required = false) SaveSnapshotRequest request) {
        SummarySnapshot created = summaryService.saveSnapshot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/snapshots/{id}")
    public ResponseEntity<SummarySnapshot> getSnapshotById(@PathVariable Long id) {
        return ResponseEntity.ok(summaryService.getSnapshotById(id));
    }
}
