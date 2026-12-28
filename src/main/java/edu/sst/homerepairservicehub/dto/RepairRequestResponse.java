package edu.sst.homerepairservicehub.dto;

import java.util.List;

public record RepairRequestResponse(Long id, String title, String problemDescription, List<String> tags, Long ownerId) {}
