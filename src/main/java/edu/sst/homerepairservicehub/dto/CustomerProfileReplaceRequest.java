package edu.sst.homerepairservicehub.dto;

import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CustomerProfileReplaceRequest(
    @NotBlank @TrimmedSize(min = 2, max = 100) String customerName,
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @TrimmedSize(min = 5, max = 1000) String serviceArea,
    @NotNull @Size(max = 10) List<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags
) {}
