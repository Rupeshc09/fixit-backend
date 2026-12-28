package com.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.dto.CategoryRequest;
import com.dto.CategoryResponse;
import com.entity.Category;
import com.repository.CategoryRepository;
import com.repository.RepairServiceRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final CategoryRepository categories;
    private final RepairServiceRepository services;

    public List<CategoryResponse> getAll() {
        return categories.findAll().stream().map(this::toResponse).toList();
    }

    public CategoryResponse getOne(Long id) {
        return toResponse(find(id));
    }

    public CategoryResponse create(CategoryRequest r) {
        if (categories.existsByNameIgnoreCase(r.name()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        Category c = new Category();
        c.setName(r.name());
        c.setDescription(r.description());
        return toResponse(categories.save(c));
    }

    public CategoryResponse update(Long id, CategoryRequest r) {
        Category c = find(id);
        if (!c.getName().equalsIgnoreCase(r.name())
                && categories.existsByNameIgnoreCase(r.name()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        c.setName(r.name());
        c.setDescription(r.description());
        return toResponse(c); // transaction khatam hote hi save ho jayega
    }

    public void delete(Long id) {
        Category c = find(id);
        if (services.existsByCategoryCategoryId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Delete its services first");
        categories.delete(c);
    }

    private Category find(Long id) {
        return categories.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getCategoryId(), c.getName(), c.getDescription());
    }
}