package com.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.entity.RepairService;

public interface RepairServiceRepository extends JpaRepository<RepairService, Long> {
    List<RepairService> findByCategoryCategoryId(Long categoryId);
    boolean existsByCategoryCategoryId(Long categoryId);
}