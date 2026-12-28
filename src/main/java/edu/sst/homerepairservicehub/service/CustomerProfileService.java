package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.exception.*;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerProfileService {
    private final CustomerProfileRepository repository;
    public CustomerProfileService(CustomerProfileRepository repository) { this.repository = repository; }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        ensureEmailUnique(request.email(), null);
        CustomerProfile p = new CustomerProfile();
        p.setCustomerName(request.customerName().strip());
        p.setEmail(request.email().strip());
        p.setServiceArea(request.serviceArea().strip());
        p.setTags(trimTags(request.tags()));
        try { return toResponse(repository.saveAndFlush(p)); }
        catch (DataIntegrityViolationException ex) { throw new DuplicateCustomerProfileEmailException("Customer profile email already exists"); }
    }

    public CustomerProfileResponse findById(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException("Customer profile not found")));
    }

    public CustomerProfilePageResponse findAll(int page, int size) {
        return toPage(repository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))));
    }

    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPage(repository.findDistinctByTag(tag.strip(), PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile p = repository.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException("Customer profile not found"));
        ensureEmailUnique(request.email(), id);
        p.setCustomerName(request.customerName().strip());
        p.setEmail(request.email().strip());
        p.setServiceArea(request.serviceArea().strip());
        p.setTags(trimTags(request.tags()));
        try { return toResponse(repository.saveAndFlush(p)); }
        catch (DataIntegrityViolationException ex) { throw new DuplicateCustomerProfileEmailException("Customer profile email already exists"); }
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile p = repository.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException("Customer profile not found"));
        if (request.isCustomerNamePresent()) { requirePatchValue(request.getCustomerName(), "customerName"); p.setCustomerName(request.getCustomerName().strip()); }
        if (request.isEmailPresent()) { requirePatchValue(request.getEmail(), "email"); ensureEmailUnique(request.getEmail(), id); p.setEmail(request.getEmail().strip()); }
        if (request.isServiceAreaPresent()) { requirePatchValue(request.getServiceArea(), "serviceArea"); p.setServiceArea(request.getServiceArea().strip()); }
        if (request.isTagsPresent()) {
            if (request.getTags() == null) throw new InvalidRequestException("tags must not be null");
            p.setTags(trimTags(request.getTags()));
        }
        try { return toResponse(repository.saveAndFlush(p)); }
        catch (DataIntegrityViolationException ex) { throw new DuplicateCustomerProfileEmailException("Customer profile email already exists"); }
    }

    private void ensureEmailUnique(String email, Long id) {
        repository.findByEmailIgnoreCase(email.strip()).ifPresent(p -> { if (id == null || !p.getId().equals(id)) throw new DuplicateCustomerProfileEmailException("Customer profile email already exists"); });
    }
    private static void requirePatchValue(String value, String field) { if (value == null) throw new InvalidRequestException(field + " must not be null"); }
    private static List<String> trimTags(List<String> tags) {
        List<String> result = new ArrayList<>();
        for (String tag : tags) result.add(tag.strip());
        return result;
    }
    private CustomerProfilePageResponse toPage(Page<CustomerProfile> page) {
        List<CustomerProfileResponse> content = page.getContent().stream().map(this::toResponse).toList();
        boolean first = page.getTotalElements() == 0 || page.isFirst();
        boolean last = page.getTotalElements() == 0 || page.isLast();
        return new CustomerProfilePageResponse(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(), first, last);
    }
    private CustomerProfileResponse toResponse(CustomerProfile p) {
        return new CustomerProfileResponse(p.getId(), p.getCustomerName(), p.getEmail(), p.getServiceArea(), new ArrayList<>(p.getTags()));
    }
}
