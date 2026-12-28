package edu.sst.homerepairservicehub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import edu.sst.homerepairservicehub.validation.TrimmedSize;
import edu.sst.homerepairservicehub.validation.ValidCustomerProfilePatch;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

@ValidCustomerProfilePatch
public class CustomerProfilePatchRequest {
    @TrimmedSize(min = 2, max = 100)
    private String customerName;

    @Email
    @Size(max = 254)
    private String email;

    @TrimmedSize(min = 5, max = 1000)
    private String serviceArea;

    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> tags;

    private boolean customerNamePresent, emailPresent, serviceAreaPresent, tagsPresent;

    @JsonSetter("customerName") public void setCustomerName(String v) { customerNamePresent = true; customerName = v; }
    @JsonSetter("email") public void setEmail(String v) { emailPresent = true; email = v; }
    @JsonSetter("serviceArea") public void setServiceArea(String v) { serviceAreaPresent = true; serviceArea = v; }
    @JsonSetter("tags") public void setTags(List<String> v) { tagsPresent = true; tags = v; }

    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getServiceArea() { return serviceArea; }
    public List<String> getTags() { return tags; }
    public boolean isCustomerNamePresent() { return customerNamePresent; }
    public boolean isEmailPresent() { return emailPresent; }
    public boolean isServiceAreaPresent() { return serviceAreaPresent; }
    public boolean isTagsPresent() { return tagsPresent; }
}
