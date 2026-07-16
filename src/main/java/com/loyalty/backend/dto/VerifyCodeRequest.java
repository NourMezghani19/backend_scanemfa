package com.loyalty.backend.dto;

public record VerifyCodeRequest(String email, String code) {}