package com.fixit.auth.dto;


public record UserResponse(Long userId, String fullName, String email, String role) {}