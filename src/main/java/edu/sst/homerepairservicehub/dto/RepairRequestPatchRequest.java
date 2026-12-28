package edu.sst.homerepairservicehub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import edu.sst.homerepairservicehub.validation.TrimmedSize;
import edu.sst.homerepairservicehub.validation.ValidRepairRequestPatch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

@ValidRepairRequestPatch
public class RepairRequestPatchRequest {
    @TrimmedSize(min = 2, max = 100)
    private String title;

    @TrimmedSize(min = 5, max = 1000)
    private String problemDescription;

    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags;

    @Positive
    private Long ownerId;

    private boolean titlePresent, problemDescriptionPresent, tagsPresent, ownerIdPresent;

    @JsonSetter("title") public void setTitle(String v) { titlePresent = true; title = v; }
    @JsonSetter("problemDescription") public void setProblemDescription(String v) { problemDescriptionPresent = true; problemDescription = v; }
    @JsonSetter("tags") public void setTags(List<String> v) { tagsPresent = true; tags = v; }
    @JsonSetter("ownerId") public void setOwnerId(Long v) { ownerIdPresent = true; ownerId = v; }

    public String getTitle() { return title; }
    public String getProblemDescription() { return problemDescription; }
    public List<String> getTags() { return tags; }
    public Long getOwnerId() { return ownerId; }
    public boolean isTitlePresent() { return titlePresent; }
    public boolean isProblemDescriptionPresent() { return problemDescriptionPresent; }
    public boolean isTagsPresent() { return tagsPresent; }
    public boolean isOwnerIdPresent() { return ownerIdPresent; }
}
