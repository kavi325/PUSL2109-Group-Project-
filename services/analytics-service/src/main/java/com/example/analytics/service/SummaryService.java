package com.example.analytics.service;

import com.example.analytics.entity.Summary;
import com.example.analytics.repository.SummaryRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SummaryService {

    private static final List<String> allowedCategories = List.of(
            "REGISTERED", "DONATED", "REPAIRED", "REFURBISHED", "HARVESTED", "RECYCLED"
    );

    private final SummaryRepo summaryRepo;

    public SummaryService(SummaryRepo summaryRepo) {
        this.summaryRepo = summaryRepo;
    }

    public Page<Summary> getAllSummaries(int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return summaryRepo.findAll(pageable);
    }

    public Summary getSummaryById(Integer id) {
        return summaryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Summary not found with id: " + id));
    }

    public Page<Summary> searchByCategory(String category, int page, int size, String sortBy, String dir) {
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return summaryRepo.findByCategoryContainingIgnoreCase(category, pageable);
    }

    public Page<Summary> filterByCategory(String category, int page, int size, String sortBy, String dir) {
        validateCategory(category);
        Pageable pageable = buildPageable(page, size, sortBy, dir);
        return summaryRepo.findByCategory(category, pageable);
    }

    public Summary createSummary(Summary summary) {
        validateFields(summary);
        return summaryRepo.save(summary);
    }

    public Summary updateSummary(Integer id, Summary updated) {
        Summary existing = getSummaryById(id);
        validateFields(updated);

        // Business rule: a count can only increase by a positive number
        int increase = updated.getTotalCount() - existing.getTotalCount();
        if (increase <= 0) {
            throw new IllegalArgumentException(
                    "Count can only increase by a positive number. Current count: " + existing.getTotalCount());
        }

        existing.setCategory(updated.getCategory());
        existing.setTotalCount(updated.getTotalCount());
        existing.setNote(updated.getNote());
        return summaryRepo.save(existing);
    }

    public void deleteSummary(Integer id) {
        Summary existing = getSummaryById(id);
        summaryRepo.delete(existing);
    }

    private Pageable buildPageable(int page, int size, String sortBy, String dir) {
        Sort sort = "desc".equalsIgnoreCase(dir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }

    private void validateFields(Summary summary) {
        if (summary.getCategory() == null || summary.getCategory().isBlank()) {
            throw new IllegalArgumentException("category is required");
        }
        validateCategory(summary.getCategory());
        if (summary.getTotalCount() == null || summary.getTotalCount() < 0) {
            throw new IllegalArgumentException("totalCount must be 0 or greater");
        }
    }

    private void validateCategory(String category) {
        if (category == null || !allowedCategories.contains(category)) {
            throw new IllegalArgumentException("Invalid category. Allowed values: " + allowedCategories);
        }
    }
}
