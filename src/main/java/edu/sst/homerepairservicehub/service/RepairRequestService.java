package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.*;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.RepairRequestNotFoundException;
import edu.sst.homerepairservicehub.model.CustomerProfile;
import edu.sst.homerepairservicehub.model.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepairRequestService {
    private final RepairRequestRepository repository;
    private final CustomerProfileRepository profiles;

    public RepairRequestService(RepairRequestRepository repository, CustomerProfileRepository profiles) { this.repository = repository; this.profiles = profiles; }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        RepairRequest r = new RepairRequest();
        r.setTitle(request.title().strip());
        r.setProblemDescription(request.problemDescription().strip());
        r.setTags(trimTags(request.tags()));
        r.setOwner(owner(request.ownerId()));
        return toResponse(repository.save(r));
    }

    public RepairRequestResponse findById(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> new RepairRequestNotFoundException("Repair request not found")));
    }
    public RepairRequestPageResponse findAll(int page, int size) { return toPage(repository.findAll(paging(page,size))); }
    public RepairRequestPageResponse searchByTag(String tag, int page, int size) { return toPage(repository.findDistinctByTag(tag.strip(), paging(page,size))); }
    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        profiles.findById(ownerId).orElseThrow(() -> new CustomerProfileNotFoundException("Owner customer profile not found"));
        return toPage(repository.findByOwner_Id(ownerId, paging(page,size)));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest r = repository.findById(id).orElseThrow(() -> new RepairRequestNotFoundException("Repair request not found"));
        r.setTitle(request.title().strip()); r.setProblemDescription(request.problemDescription().strip());
        r.setTags(trimTags(request.tags())); r.setOwner(owner(request.ownerId()));
        return toResponse(repository.save(r));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest r = repository.findById(id).orElseThrow(() -> new RepairRequestNotFoundException("Repair request not found"));
        if (request.isTitlePresent()) { require(request.getTitle(),"title"); r.setTitle(request.getTitle().strip()); }
        if (request.isProblemDescriptionPresent()) { require(request.getProblemDescription(),"problemDescription"); r.setProblemDescription(request.getProblemDescription().strip()); }
        if (request.isTagsPresent()) { if (request.getTags()==null) throw new InvalidRequestException("tags must not be null"); r.setTags(trimTags(request.getTags())); }
        if (request.isOwnerIdPresent()) { if (request.getOwnerId()==null) throw new InvalidRequestException("ownerId must not be null"); r.setOwner(owner(request.getOwnerId())); }
        return toResponse(repository.save(r));
    }

    private CustomerProfile owner(Long id) { return profiles.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException("Owner customer profile not found")); }
    private static PageRequest paging(int page,int size) { return PageRequest.of(page,size,Sort.by(Sort.Direction.ASC,"id")); }
    private static void require(String value,String field) { if (value==null) throw new InvalidRequestException(field+" must not be null"); }
    private static List<String> trimTags(List<String> tags) { List<String> result=new ArrayList<>(); for(String tag:tags) result.add(tag.strip()); return result; }
    private RepairRequestPageResponse toPage(Page<RepairRequest> page) {
        List<RepairRequestResponse> content=page.getContent().stream().map(this::toResponse).toList();
        boolean first = page.getTotalElements() == 0 || page.isFirst();
        boolean last = page.getTotalElements() == 0 || page.isLast();
        return new RepairRequestPageResponse(content,page.getNumber(),page.getSize(),page.getTotalElements(),page.getTotalPages(),first,last);
    }
    private RepairRequestResponse toResponse(RepairRequest r) { return new RepairRequestResponse(r.getId(),r.getTitle(),r.getProblemDescription(),new ArrayList<>(r.getTags()),r.getOwner().getId()); }
}
