package com.example.collection.repository;

import com.example.collection.entity.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionRepo extends JpaRepository<Collection, Integer> {

    // Find addresses containing the search text, ignoring case.
    Page<Collection> findByAddressContainingIgnoreCase(String address, Pageable pageable);

    // Find jobs with the selected status.
    Page<Collection> findByStatus(String status, Pageable pageable);
}
