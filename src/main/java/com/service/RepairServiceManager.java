package com.service;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.dto.ServiceRequest;
import com.dto.ServiceResponse;
import com.entity.Category;
import com.entity.RepairService;
import com.repository.CategoryRepository;
import com.repository.RepairServiceRepository;

import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
@Transactional
public class RepairServiceManager {
    private final RepairServiceRepository services;
    private final CategoryRepository categories;

    public List<ServiceResponse> getAll(Long categoryId) {
        var list = categoryId == null
                ? services.findAll()
                : services.findByCategoryCategoryId(categoryId);
        return list.stream().map(this::toResponse).toList();
    }

    public ServiceResponse getOne(Long id) {
        return toResponse(find(id));
    }

    public ServiceResponse create(ServiceRequest r) {
        RepairService s = new RepairService();
        copy(r, s);
        return toResponse(services.save(s));
    }

    public ServiceResponse update(Long id, ServiceRequest r) {
        RepairService s = find(id);
        copy(r, s);
        return toResponse(s);
    }

    public void delete(Long id) {
        services.delete(find(id));
    }

    private void copy(ServiceRequest r, RepairService s) {
        Category c = categories.findById(r.categoryId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        s.setName(r.name());
        s.setPrice(r.price());
        s.setDurationMins(r.durationMins());
        s.setCategory(c);
    }

    private RepairService find(Long id) {
        return services.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
    }

    private ServiceResponse toResponse(RepairService s) {
        return new ServiceResponse(s.getServiceId(), s.getName(), s.getPrice(),
                s.getDurationMins(), s.getCategory().getCategoryId(),
                s.getCategory().getName());
    }
}