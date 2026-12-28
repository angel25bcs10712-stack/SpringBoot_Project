package edu.sst.homerepairservicehub.controller;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.service.RepairRequestService;
import edu.sst.homerepairservicehub.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
@Validated
public class RepairRequestController {
    private final RepairRequestService service;
    public RepairRequestController(RepairRequestService service) { this.service = service; }

    @PostMapping
    public RepairRequestResponse create(@Valid @RequestBody RepairRequestCreateRequest request) { return service.create(request); }

    @GetMapping
    public RepairRequestPageResponse findAll(@RequestParam(defaultValue="0") @Min(0) int page,
                                             @RequestParam(defaultValue="10") @Min(1) @Max(100) int size) {
        return service.findAll(page,size);
    }

    @GetMapping("/{id}")
    public RepairRequestResponse findById(@PathVariable @Positive Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public RepairRequestResponse replace(@PathVariable @Positive Long id, @Valid @RequestBody RepairRequestReplaceRequest request) {
        return service.replace(id,request);
    }

    @PatchMapping("/{id}")
    public RepairRequestResponse patch(@PathVariable @Positive Long id, @Valid @RequestBody RepairRequestPatchRequest request) {
        return service.patch(id,request);
    }

    @GetMapping("/search")
    public RepairRequestPageResponse searchByTag(@RequestParam @NotBlank @TrimmedSize(min = 1, max = 40) String tag,
                                                 @RequestParam(defaultValue = "0") @Min(0) int page,
                                                 @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return service.searchByTag(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public RepairRequestPageResponse findByOwnerId(@PathVariable @Positive Long ownerId,
                                                    @RequestParam(defaultValue="0") @Min(0) int page,
                                                    @RequestParam(defaultValue="10") @Min(1) @Max(100) int size) {
        return service.findByOwnerId(ownerId,page,size);
    }
}
