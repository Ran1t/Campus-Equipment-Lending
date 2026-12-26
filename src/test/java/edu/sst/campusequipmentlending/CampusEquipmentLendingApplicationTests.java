package edu.sst.campusequipmentlending;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:campus-api-tests;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class CampusEquipmentLendingApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void profileAndListingApiCoversCrudSearchValidationAndOwnership() throws Exception {
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));

        MvcResult createdProfile = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Media Lab Lending Desk","contactEmail":"media-desk@example.test",
                                 "equipmentSummary":"Camera and audio equipment","supportedCategories":["media"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.contactEmail").value("media-desk@example.test"))
                .andReturn();
        long profileId = idFrom(createdProfile);

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.content[0].supportedCategories[0]").value("media"));
        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(profileId))
                .andExpect(jsonPath("$.contactEmail").value("media-desk@example.test"));
        mockMvc.perform(get("/api/profiles/search").param("tag", "MEDIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(profileId));
        mockMvc.perform(get("/api/profiles/search").param("tag", "no-match"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        mockMvc.perform(get("/api/profiles/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","contactEmail":"invalid","equipmentSummary":"x",
                                 "supportedCategories":[]}
                                """))
                .andExpect(status().isBadRequest());

        MvcResult secondProfile = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Other Desk","contactEmail":"other@example.test",
                                 "equipmentSummary":"Other equipment","supportedCategories":["other"]}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long secondProfileId = idFrom(secondProfile);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Duplicate Desk","contactEmail":"MEDIA-DESK@example.test",
                                 "equipmentSummary":"Duplicate","supportedCategories":[]}
                                """))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contactEmail\":\"other@example.test\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Media Lending Desk","contactEmail":"media-desk@example.test",
                                 "equipmentSummary":"Updated camera and audio equipment",
                                 "supportedCategories":["media","video"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Media Lending Desk"))
                .andExpect(jsonPath("$.supportedCategories.length()").value(2));
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Patched Media Desk\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Patched Media Desk"))
                .andExpect(jsonPath("$.contactEmail").value("media-desk@example.test"))
                .andExpect(jsonPath("$.equipmentSummary").value("Updated camera and audio equipment"))
                .andExpect(jsonPath("$.supportedCategories.length()").value(2));
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contactEmail\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supportedCategories\":null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":"Broken listing","description":"No valid owner",
                                 "categories":["camera"],"ownerId":999999}
                                """))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":" ","description":"Invalid","categories":["camera"],"ownerId":%d}
                                """.formatted(profileId)))
                .andExpect(status().isBadRequest());

        MvcResult createdItem = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag",
                                 "categories":["camera"],"ownerId":%d}
                                """.formatted(profileId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(profileId))
                .andReturn();
        long itemId = idFrom(createdItem);

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].assetName").value("Camera CAM-014"));
        mockMvc.perform(get("/api/listings/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(profileId));
        mockMvc.perform(get("/api/listings/search").param("tag", "CAMERA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(itemId));
        mockMvc.perform(get("/api/listings/search").param("tag", "missing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(itemId));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", secondProfileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"assetName":"Camera CAM-014 Updated","description":"Full replacement",
                                 "categories":["camera","video"],"ownerId":%d}
                                """.formatted(secondProfileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014 Updated"))
                .andExpect(jsonPath("$.ownerId").value(secondProfileId))
                .andExpect(jsonPath("$.categories.length()").value(2));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", secondProfileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(itemId));
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Patched description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014 Updated"))
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.ownerId").value(secondProfileId))
                .andExpect(jsonPath("$.categories.length()").value(2));
        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerId\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categories\":null}"))
                .andExpect(status().isBadRequest());
    }

    private long idFrom(MvcResult result) throws Exception {
        return ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.id")).longValue();
    }
}
