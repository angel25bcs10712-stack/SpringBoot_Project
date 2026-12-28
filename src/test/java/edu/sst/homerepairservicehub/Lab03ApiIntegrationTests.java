package edu.sst.homerepairservicehub;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import edu.sst.homerepairservicehub.service.CustomerProfileService;
import edu.sst.homerepairservicehub.service.RepairRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
@Import(Lab03ApiIntegrationTests.BoomControllerConfig.class)
class Lab03ApiIntegrationTests {

    @TestConfiguration
    static class BoomControllerConfig {
        @RestController
        static class BoomController {
            @GetMapping("/api/test/boom")
            public String boom() {
                throw new IllegalStateException("sensitive internal detail");
            }
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerProfileRepository profileRepository;

    @Autowired
    private RepairRequestRepository repairRequestRepository;

    @Autowired
    private CustomerProfileService profileService;

    @Autowired
    private RepairRequestService repairRequestService;

    @BeforeEach
    void cleanDatabase() {
        repairRequestRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void validProfileAndListingCrudAndPaginationAndSearch() throws Exception {
        long owner1 = createProfile("  Alice Smith  ", "alice@example.com", "  North District  ", "[\"  plumbing  \",\"PLUMBING\"]");
        long owner2 = createProfile("Bob Jones", "bob@example.com", "South District", "[\"electrical\",\"plumbing\"]");
        long owner3 = createProfile("Cara Lee", "cara@example.com", "West District", "[]");

        mockMvc.perform(get("/api/profiles/{id}", owner1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Alice Smith"))
                .andExpect(jsonPath("$.serviceArea").value("North District"))
                .andExpect(jsonPath("$.tags", contains("plumbing", "PLUMBING")));

        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(owner1))
                .andExpect(jsonPath("$.content[1].id").value(owner2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        // Out-of-range page when records exist
        mockMvc.perform(get("/api/profiles").param("page", "5").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        // Distinct tag search with surrounding whitespace
        mockMvc.perform(get("/api/profiles/search").param("tag", "  plumbing  ").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(owner1))
                .andExpect(jsonPath("$.content[1].id").value(owner2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        // Empty search results on page 0 and out-of-range page 2: first and last are both true
        for (int p : new int[] {0, 2}) {
            mockMvc.perform(get("/api/profiles/search").param("tag", "carpentry").param("page", String.valueOf(p)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(0)))
                    .andExpect(jsonPath("$.totalElements").value(0))
                    .andExpect(jsonPath("$.totalPages").value(0))
                    .andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true));
        }

        long listing1 = createListing("  Fix sink  ", "  Kitchen sink pipe leaking  ", "[\"plumbing\",\"PLUMBING\"]", owner1);
        long listing2 = createListing("Fix outlet", "Bedroom outlet not working", "[\"electrical\"]", owner1);

        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(listing1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/api/listings/search").param("tag", "  plumbing  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(listing1))
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", owner1).param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id").value(listing1))
                .andExpect(jsonPath("$.content[1].id").value(listing2))
                .andExpect(jsonPath("$.totalElements").value(2));

        // Existing owner with zero listings -> 200 empty page
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", owner3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        // Non-existent owner -> 404 (not empty 200)
        mockMvc.perform(get("/api/listings/by-owner/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void trimmedValidationAndBoundaryRules() throws Exception {
        // Trimmed too short despite raw length >= 2 / >= 5
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"  a  \",\"email\":\"bad\",\"serviceArea\":\"  1234  \",\"tags\":[\"   \"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.serviceArea").exists())
                .andExpect(jsonPath("$.errors['tags[0]']").exists());

        // Exact max trimmed lengths with surrounding spaces should succeed
        String name100 = "a".repeat(100);
        String tag40 = "t".repeat(40);
        String area1000 = "s".repeat(1000);
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"  " + name100 + "  \",\"email\":\"max@example.com\",\"serviceArea\":\"  " + area1000 + "  \",\"tags\":[\"  " + tag40 + "  \"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value(name100))
                .andExpect(jsonPath("$.serviceArea").value(area1000))
                .andExpect(jsonPath("$.tags[0]").value(tag40));

        // Search tag with trimmed length 40 succeeds; 41 fails; blank fails
        mockMvc.perform(get("/api/profiles/search").param("tag", "  " + tag40 + "  "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(get("/api/profiles/search").param("tag", "t".repeat(41)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        // 11 tags rejected; null tags rejected
        String elevenTags = "[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"g\",\"h\",\"i\",\"j\",\"k\"]";
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Valid Name\",\"email\":\"t@example.com\",\"serviceArea\":\"Valid area\",\"tags\":" + elevenTags + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tags").exists());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Valid Name\",\"email\":\"t@example.com\",\"serviceArea\":\"Valid area\",\"tags\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tags").exists());

        assertEquals(1, profileRepository.count());
    }

    @Test
    void patchSemanticsEmptyNoOpClearTagsAndRejectExplicitNullOrBlank() throws Exception {
        long ownerId = createProfile("Alice Smith", "alice@example.com", "North District", "[\"plumbing\"]");
        long listingId = createListing("Fix sink", "Leaking kitchen pipe", "[\"plumbing\"]", ownerId);

        // Empty PATCH is a valid no-op for both resources
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Alice Smith"))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.serviceArea").value("North District"))
                .andExpect(jsonPath("$.tags", contains("plumbing")));

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fix sink"))
                .andExpect(jsonPath("$.problemDescription").value("Leaking kitchen pipe"))
                .andExpect(jsonPath("$.tags", contains("plumbing")))
                .andExpect(jsonPath("$.ownerId").value(ownerId));

        // Explicit nulls rejected with field errors
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":null,\"email\":null,\"serviceArea\":null,\"tags\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.serviceArea").exists())
                .andExpect(jsonPath("$.errors.tags").exists());

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":null,\"problemDescription\":null,\"tags\":null,\"ownerId\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.problemDescription").exists())
                .andExpect(jsonPath("$.errors.tags").exists())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        // Blank email / blank serviceArea / blank problemDescription rejected
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"   \",\"serviceArea\":\"     \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.serviceArea").exists());

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  a  \",\"problemDescription\":\"     \",\"ownerId\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.problemDescription").exists())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        // Empty array clears tags without affecting other fields
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Alice Smith"))
                .andExpect(jsonPath("$.tags", hasSize(0)));

        mockMvc.perform(patch("/api/listings/{id}", listingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tags\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fix sink"))
                .andExpect(jsonPath("$.tags", hasSize(0)));

        // Direct service calls also enforce explicit null checks via InvalidRequestException
        CustomerProfilePatchRequest profilePatch = new CustomerProfilePatchRequest();
        profilePatch.setCustomerName(null);
        assertThrows(InvalidRequestException.class, () -> profileService.patch(ownerId, profilePatch));

        RepairRequestPatchRequest listingPatch = new RepairRequestPatchRequest();
        listingPatch.setOwnerId(null);
        assertThrows(InvalidRequestException.class, () -> repairRequestService.patch(listingId, listingPatch));
    }

    @Test
    void duplicateEmailReturns409AndLeavesDataUnchanged() throws Exception {
        long p1 = createProfile("Alice Smith", "alice@example.com", "North District", "[]");
        long p2 = createProfile("Bob Jones", "bob@example.com", "South District", "[]");

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Other User\",\"email\":\"ALICE@example.com\",\"serviceArea\":\"East District\",\"tags\":[]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(put("/api/profiles/{id}", p2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"Bob Updated\",\"email\":\"ALICE@example.com\",\"serviceArea\":\"South District\",\"tags\":[]}"))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/profiles/{id}", p2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ALICE@example.com\"}"))
                .andExpect(status().isConflict());

        // Own email with changed case is allowed
        mockMvc.perform(patch("/api/profiles/{id}", p1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ALICE@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ALICE@example.com"));

        // Verify Bob was unchanged after failed PUT/PATCH
        mockMvc.perform(get("/api/profiles/{id}", p2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Bob Jones"))
                .andExpect(jsonPath("$.email").value("bob@example.com"));
    }

    @Test
    void parameterValidationMalformedRequestsFrameworkErrorsAndCatchAll() throws Exception {
        mockMvc.perform(get("/api/profiles/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/listings/-5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/profiles").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.page").exists())
                .andExpect(jsonPath("$.errors.size").exists());

        mockMvc.perform(get("/api/profiles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.id").exists());

        mockMvc.perform(get("/api/profiles/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isEmpty());

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/profiles"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));

        mockMvc.perform(get("/api/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(jsonPath("$.path").value("/api/test/boom"))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    private long createProfile(String name, String email, String area, String tagsJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerName\":\"" + name + "\",\"email\":\"" + email + "\",\"serviceArea\":\"" + area + "\",\"tags\":" + tagsJson + "}"))
                .andExpect(status().isOk())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private long createListing(String title, String description, String tagsJson, long ownerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"problemDescription\":\"" + description + "\",\"tags\":" + tagsJson + ",\"ownerId\":" + ownerId + "}"))
                .andExpect(status().isOk())
                .andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
