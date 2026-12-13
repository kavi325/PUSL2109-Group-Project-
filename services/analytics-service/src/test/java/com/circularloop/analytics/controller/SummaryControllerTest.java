package com.circularloop.analytics.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.circularloop.analytics.dto.OverviewResponse;
import com.circularloop.analytics.exception.GlobalExceptionHandler;
import com.circularloop.analytics.exception.SnapshotNotFoundException;
import com.circularloop.analytics.model.SummarySnapshot;
import com.circularloop.analytics.service.SummaryService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class SummaryControllerTest {

    @Mock
    private SummaryService summaryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        SummaryController controller = new SummaryController(summaryService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getOverviewReturnsTotals() throws Exception {
        OverviewResponse overview = new OverviewResponse(5, 1, 1, 1, 2, 1, false, LocalDateTime.now());
        when(summaryService.getOverview()).thenReturn(overview);

        mockMvc.perform(get("/api/v1/summaries/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registered").value(5))
                .andExpect(jsonPath("$.harvested").value(2))
                .andExpect(jsonPath("$.recycled").value(1));
    }

    @Test
    void getActivityWithInvalidDaysReturnsBadRequest() throws Exception {
        when(summaryService.getRecentActivity(0))
                .thenThrow(new IllegalArgumentException("Days parameter must be between 1 and 30"));

        mockMvc.perform(get("/api/v1/summaries/activity?days=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Days parameter must be between 1 and 30"));
    }

    @Test
    void getMissingSnapshotReturnsNotFound() throws Exception {
        when(summaryService.getSnapshotById(99L))
                .thenThrow(new SnapshotNotFoundException("Snapshot not found with id 99"));

        mockMvc.perform(get("/api/v1/summaries/snapshots/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Snapshot not found with id 99"));
    }

    @Test
    void postSnapshotReturnsCreated() throws Exception {
        SummarySnapshot created = new SummarySnapshot();
        created.setId(6L);
        created.setRegisteredCount(6);
        created.setNote("After demo");
        when(summaryService.saveSnapshot(any())).thenReturn(created);

        mockMvc.perform(post("/api/v1/summaries/snapshots")
                        .contentType(MediaType.valueOf("application/json"))
                        .content("{\"note\":\"After demo\",\"registeredCount\":6}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registeredCount").value(6))
                .andExpect(jsonPath("$.note").value("After demo"));
    }
}
