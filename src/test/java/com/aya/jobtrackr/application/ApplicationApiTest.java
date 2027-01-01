package com.aya.jobtrackr.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class ApplicationApiTest {
    private static final String URL = "/api/applications";
    private static final String VALID_BODY = """
            {"companyName":"CGI","roleTitle":"QA Engineer","status":"APPLIED"}
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ApplicationRepository repository;

    @Test
    void createsAnApplication() throws Exception {
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.companyName").value("CGI"));
    }

    @Test
    void listsApplications() throws Exception {
        Long id = saveApplication();

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
    }

    @Test
    void updatesTheStatusOfAnExistingApplication() throws Exception {
        Long id = saveApplication();
        String update = """
                {"companyName":"CGI","roleTitle":"QA Engineer","status":"OFFER"}
                """;

        mvc.perform(put(URL + "/{id}", id).contentType(APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mvc.perform(get(URL + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OFFER"));
    }

    @Test
    void deletedApplicationCannotBeRead() throws Exception {
        Long id = saveApplication();

        mvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get(URL + "/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void returns404WhenApplicationDoesNotExist() throws Exception {
        mvc.perform(get(URL + "/999999")).andExpect(status().isNotFound());
    }

    @Test
    void cannotUpdateMissingApplication() throws Exception {
        mvc.perform(put(URL + "/999999").contentType(APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotDeleteMissingApplication() throws Exception {
        mvc.perform(delete(URL + "/999999")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"companyName\":\"CGI\",\"roleTitle\":\"  \",\"status\":\"APPLIED\"}",
            "{\"companyName\":\"CGI\",\"roleTitle\":\"QA\",\"status\":\"UNKNOWN\"}",
            "{\"companyName\":\"CGI\",\"roleTitle\":\"QA\",\"status\":\"APPLIED\",\"appliedDate\":\"bad-date\"}"
    })
    void rejectsInvalidInput(String json) throws Exception {
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private Long saveApplication() {
        Application application = new Application(null, "CGI", "QA Engineer", Status.APPLIED, null, "");
        return repository.save(application).getId();
    }
}
