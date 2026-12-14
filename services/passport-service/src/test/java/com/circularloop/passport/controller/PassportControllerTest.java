package com.circularloop.passport.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.circularloop.passport.dto.AppendEventRequest;
import com.circularloop.passport.dto.PassportEventResponse;
import com.circularloop.passport.dto.PassportSummaryResponse;
import com.circularloop.passport.dto.PassportTimelineResponse;
import com.circularloop.passport.exception.GlobalExceptionHandler;
import com.circularloop.passport.exception.PassportConflictException;
import com.circularloop.passport.exception.PassportNotFoundException;
import com.circularloop.passport.model.PassportEventType;
import com.circularloop.passport.service.PassportService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.context.annotation.Import;

@WebMvcTest(PassportController.class)
@Import(GlobalExceptionHandler.class)
class PassportControllerTest {

    private static final String BASE_PATH = "/api/passports";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PassportService passportService;

    @Test
    void getListPassportsReturnsOkJsonArray() throws Exception {
        UUID passportId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        when(passportService.listAllPassports()).thenReturn(List.of(
                new PassportSummaryResponse(
                        passportId,
                        deviceId,
                        Instant.parse("2026-01-01T10:00:00Z"),
                        PassportEventType.REGISTERED,
                        false,
                        1)));

        mockMvc.perform(get(BASE_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].passportId").value(passportId.toString()))
                .andExpect(jsonPath("$[0].deviceId").value(deviceId.toString()))
                .andExpect(jsonPath("$[0].eventCount").value(1));
    }

    @Test
    void getV1EventsReturnsOkWithEmptyPage() throws Exception {
        PageRequest pageable = PageRequest.of(0, 5);
        when(passportService.listEvents(0, 5)).thenReturn(Page.empty(pageable));

        mockMvc.perform(get("/api/v1/passports/events")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getEventsUsesDefaultPageAndSize() throws Exception {
        when(passportService.listEvents(0, 20))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        mockMvc.perform(get(BASE_PATH + "/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void postCreatePassportReturnsCreated() throws Exception {
        UUID passportId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        when(passportService.createPassport(any())).thenReturn(
                timeline(passportId, deviceId, PassportEventType.REGISTERED));

        mockMvc.perform(post(BASE_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deviceId": "%s"
                                }
                                """.formatted(deviceId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passportId").value(passportId.toString()))
                .andExpect(jsonPath("$.deviceId").value(deviceId.toString()));
    }

    @Test
    void postCreatePassportWithoutDeviceIdReturnsBadRequestErrorShape() throws Exception {
        mockMvc.perform(post(BASE_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "actorId": "%s"
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void getDeviceTimelineReturnsOk() throws Exception {
        UUID passportId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        when(passportService.getTimelineByDeviceId(deviceId, PassportEventType.REGISTERED))
                .thenReturn(timeline(passportId, deviceId, PassportEventType.REGISTERED));

        mockMvc.perform(get(BASE_PATH + "/device/" + deviceId)
                        .param("eventType", "REGISTERED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passportId").value(passportId.toString()))
                .andExpect(jsonPath("$.events").isArray());
    }

    @Test
    void getUnknownDeviceTimelineReturnsNotFoundErrorShape() throws Exception {
        UUID deviceId = UUID.randomUUID();
        when(passportService.getTimelineByDeviceId(deviceId, null))
                .thenThrow(new PassportNotFoundException("Passport not found for this device"));

        mockMvc.perform(get(BASE_PATH + "/device/" + deviceId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Passport not found for this device"));
    }

    @Test
    void getDeviceTimelineWithMalformedUuidReturnsBadRequest() throws Exception {
        mockMvc.perform(get(BASE_PATH + "/device/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void postAppendEventReturnsCreated() throws Exception {
        UUID passportId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        when(passportService.appendEvent(eq(deviceId), any(AppendEventRequest.class)))
                .thenReturn(new PassportEventResponse(
                        eventId,
                        passportId,
                        deviceId,
                        PassportEventType.REPAIRED,
                        null,
                        null,
                        "repair-service",
                        "Device repaired",
                        Instant.parse("2026-01-02T10:00:00Z")));

        mockMvc.perform(post(BASE_PATH + "/device/" + deviceId + "/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventType": "REPAIRED",
                                  "source": "repair-service",
                                  "description": "Device repaired"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(eventId.toString()))
                .andExpect(jsonPath("$.eventType").value("REPAIRED"));
    }

    @Test
    void postAppendEventForClosedPassportReturnsConflictErrorShape() throws Exception {
        UUID deviceId = UUID.randomUUID();
        when(passportService.appendEvent(eq(deviceId), any(AppendEventRequest.class)))
                .thenThrow(new PassportConflictException(
                        "No events can be added after a passport is closed"));

        mockMvc.perform(post(BASE_PATH + "/device/" + deviceId + "/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventType": "REPAIRED"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("No events can be added after a passport is closed"));
    }

    @Test
    void postAppendEventWithInvalidEnumReturnsBadRequest() throws Exception {
        mockMvc.perform(post(BASE_PATH + "/device/" + UUID.randomUUID() + "/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "eventType": "NOT_A_REAL_EVENT"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void getPartHistoryReturnsOk() throws Exception {
        UUID passportId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        UUID partId = UUID.randomUUID();
        when(passportService.getPartHistory(partId)).thenReturn(List.of(
                new PassportEventResponse(
                        UUID.randomUUID(),
                        passportId,
                        deviceId,
                        PassportEventType.PART_LISTED,
                        partId,
                        null,
                        "component-service",
                        "Part listed",
                        Instant.parse("2026-01-02T10:00:00Z"))));

        mockMvc.perform(get(BASE_PATH + "/parts/" + partId + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].partId").value(partId.toString()))
                .andExpect(jsonPath("$[0].eventType").value("PART_LISTED"));
    }

    @Test
    void putAndDeletePassportEndpointsAreNotAllowed() throws Exception {
        UUID passportId = UUID.randomUUID();
        MockHttpServletRequestBuilder putRequest = put(BASE_PATH + "/" + passportId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}");

        mockMvc.perform(putRequest)
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(delete(BASE_PATH + "/" + passportId))
                .andExpect(status().isMethodNotAllowed());
    }

    private PassportTimelineResponse timeline(
            UUID passportId,
            UUID deviceId,
            PassportEventType latestEventType) {
        return new PassportTimelineResponse(
                passportId,
                deviceId,
                Instant.parse("2026-01-01T10:00:00Z"),
                latestEventType,
                false,
                1,
                List.of());
    }
}
