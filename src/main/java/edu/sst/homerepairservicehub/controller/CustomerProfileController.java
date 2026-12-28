package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.service.CustomerProfileService;
import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class CustomerProfileController {
    private final CustomerProfileService service;
    public CustomerProfileController(CustomerProfileService service) { this.service = service; }

    @PostMapping
    public CustomerProfileResponse create(@Valid @RequestBody CustomerProfileCreateRequest request) { return service.create(request); }

    @GetMapping
    public CustomerProfilePageResponse findAll(@RequestParam(defaultValue="0") @Min(0) int page,
                                                @RequestParam(defaultValue="10") @Min(1) @Max(100) int size) {
        return service.findAll(page,size);
    }

    @GetMapping("/{id}")
    public CustomerProfileResponse findById(@PathVariable @Positive Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public CustomerProfileResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody CustomerProfileReplaceRequest request) {
        return service.replace(id,request);
    }

    @PatchMapping("/{id}")
    public CustomerProfileResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody CustomerProfilePatchRequest request) {
        return service.patch(id,request);
    }

    @GetMapping("/search")
    public CustomerProfilePageResponse searchByTag(@RequestParam @NotBlank @TrimmedSize(min = 1, max = 40) String tag,
                                                   @RequestParam(defaultValue = "0") @Min(0) int page,
                                                   @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.searchByTag(tag, page, size);
    }
}
