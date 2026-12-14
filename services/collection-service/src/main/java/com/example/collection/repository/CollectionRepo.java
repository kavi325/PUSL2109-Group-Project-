package com.example.collection.repository;

import com.example.collection.entity.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionRepo extends JpaRepository<Collection, Integer> {

    // Search: partial, case-insensitive match on the address
    Page<Collection> findByAddressContainingIgnoreCase(String address, Pageable pageable);

    // Filter: exact status match
    Page<Collection> findByStatus(String status, Pageable pageable);
}
