package com.example.analytics.repository;

import com.example.analytics.entity.Summary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SummaryRepo extends JpaRepository<Summary, Integer> {

    Page<Summary> findByCategoryContainingIgnoreCase(String category, Pageable pageable);

    Page<Summary> findByCategory(String category, Pageable pageable);
}
