package com.example.analytics.controller;

import com.example.analytics.entity.Summary;
import com.example.analytics.service.SummaryService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/summaries")
@CrossOrigin
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping
    public ResponseEntity<Page<Summary>> getAllSummaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {
        return ResponseEntity.ok(summaryService.getAllSummaries(page, size, sortBy, dir));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSummaryById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(summaryService.getSummaryById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.valueOf(404)).body(e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Summary>> searchSummaries(
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {
        return ResponseEntity.ok(summaryService.searchByCategory(category, page, size, sortBy, dir));
    }

    @GetMapping("/category")
    public ResponseEntity<?> filterByCategory(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {
        try {
            return ResponseEntity.ok(summaryService.filterByCategory(name, page, size, sortBy, dir));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.valueOf(400)).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createSummary(@RequestBody Summary summary) {
        try {
            Summary created = summaryService.createSummary(summary);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.valueOf(400)).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSummary(@PathVariable Integer id, @RequestBody Summary summary) {
        try {
            return ResponseEntity.ok(summaryService.updateSummary(id, summary));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.valueOf(400)).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.valueOf(404)).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSummary(@PathVariable Integer id) {
        try {
            summaryService.deleteSummary(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.valueOf(404)).body(e.getMessage());
        }
    }
}
