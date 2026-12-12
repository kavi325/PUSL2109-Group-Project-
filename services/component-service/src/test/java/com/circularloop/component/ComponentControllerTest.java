package com.circularloop.component;

import com.circularloop.component.entity.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:component_test_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ComponentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void seedDataAndPaginationWork() throws Exception {
        mockMvc.perform(get("/api/v1/components?page=0&size=5&sortBy=id&dir=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements", is(6)));

        mockMvc.perform(get("/api/v1/components?page=1&size=5&sortBy=id&dir=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void crudAndReserveRulesWork() throws Exception {
        Component newPart = new Component(1, "8GB DDR5 RAM", "RAM", "TESTED_WORKING", "AVAILABLE");

        String createdJson = mockMvc.perform(post("/api/v1/components")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newPart)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.partName", is("8GB DDR5 RAM")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Component created = objectMapper.readValue(createdJson, Component.class);
        Integer id = created.getId();

        mockMvc.perform(get("/api/v1/components/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.partType", is("RAM")));

        mockMvc.perform(post("/api/v1/components/" + id + "/reserve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availability", is("RESERVED")));

        // Reserving again should fail with 400
        mockMvc.perform(post("/api/v1/components/" + id + "/reserve"))
                .andExpect(status().isBadRequest());

        // Update
        created.setPartName("16GB DDR5 RAM");
        mockMvc.perform(put("/api/v1/components/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.partName", is("16GB DDR5 RAM")));

        // Delete
        mockMvc.perform(delete("/api/v1/components/" + id))
                .andExpect(status().isNoContent());

        // Get after delete -> 404
        mockMvc.perform(get("/api/v1/components/" + id))
                .andExpect(status().isNotFound());
    }
}
