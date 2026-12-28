package com.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.dto.ServiceRequest;
import com.dto.ServiceResponse;
import com.service.RepairServiceManager;

import java.util.List;



@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class RepairServiceController {
    private final RepairServiceManager manager;

    @GetMapping
    public List<ServiceResponse> all(@RequestParam(required = false) Long categoryId) {
        return manager.getAll(categoryId);
    }

    @GetMapping("/{id}")
    public ServiceResponse one(@PathVariable Long id) {
        return manager.getOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse create(@Valid @RequestBody ServiceRequest r) {
        return manager.create(r);
    }

    @PutMapping("/{id}")
    public ServiceResponse update(@PathVariable Long id,
                                  @Valid @RequestBody ServiceRequest r) {
        return manager.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        manager.delete(id);
    }
}
