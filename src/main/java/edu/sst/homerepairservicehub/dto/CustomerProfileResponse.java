package edu.sst.homerepairservicehub.dto;

import java.util.List;

public record CustomerProfileResponse(Long id, String customerName, String email, String serviceArea, List<String> tags) {}
