package com.circularloop.passport.controller;

import com.circularloop.passport.dto.AppendEventRequest;
import com.circularloop.passport.dto.CreatePassportRequest;
import com.circularloop.passport.dto.PassportEventResponse;
import com.circularloop.passport.dto.PassportSummaryResponse;
import com.circularloop.passport.dto.PassportTimelineResponse;
import com.circularloop.passport.exception.ErrorResponse;
import com.circularloop.passport.model.PassportEventType;
import com.circularloop.passport.service.PassportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/passports", "/api/v1/passports"})
@Tag(name = "Passports", description = "Immutable device and part lifecycle timelines")
public class PassportController {

    private final PassportService passportService;

    public PassportController(PassportService passportService) {
        this.passportService = passportService;
    }

    @GetMapping
    @Operation(summary = "List passports", description = "Lists passport summaries for browsing devices.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Passport summaries retrieved"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<PassportSummaryResponse> listAllPassports() {
        return passportService.listAllPassports();
    }

    @GetMapping("/events")
    @Operation(summary = "List passport events", description = "Lists passport events ordered by occurrence time.")
    @ApiResponse(responseCode = "200", description = "Passport events retrieved")
    public Page<PassportEventResponse> listEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return passportService.listEvents(page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a passport",
            description = "Creates a passport and appends its initial REGISTERED event.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Passport created"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A passport already exists for the device",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public PassportTimelineResponse createPassport(
            @Valid @RequestBody CreatePassportRequest request) {
        return passportService.createPassport(request);
    }

    @GetMapping("/{passportId}")
    @Operation(summary = "Get a passport", description = "Returns a passport and its full event timeline.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Passport retrieved"),
            @ApiResponse(
                    responseCode = "404",
                    description = "Passport not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public PassportTimelineResponse getPassportById(
            @Parameter(description = "Passport UUID")
            @PathVariable UUID passportId) {
        return passportService.getPassportById(passportId);
    }

    @GetMapping("/device/{deviceId}")
    @Operation(
            summary = "Get a device timeline",
            description = "Returns the chronological device passport timeline, optionally filtered by event type.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Device timeline retrieved"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid device UUID or event type",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Passport not found for the device",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public PassportTimelineResponse getTimelineByDeviceId(
            @Parameter(description = "Device UUID")
            @PathVariable UUID deviceId,
            @Parameter(description = "Optional event type filter")
            @RequestParam(required = false) PassportEventType eventType) {
        return passportService.getTimelineByDeviceId(deviceId, eventType);
    }

    @PostMapping("/device/{deviceId}/events")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Append a passport event",
            description = "Adds an immutable event to a device timeline.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event appended"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid event request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "Passport not found for the device",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "The passport is closed or the event conflicts with existing data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public PassportEventResponse appendEvent(
            @Parameter(description = "Device UUID")
            @PathVariable UUID deviceId,
            @Valid @RequestBody AppendEventRequest request) {
        return passportService.appendEvent(deviceId, request);
    }

    @GetMapping("/parts/{partId}/history")
    @Operation(
            summary = "Get part history",
            description = "Returns the chronological passport events for a harvested part.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Part history retrieved"),
            @ApiResponse(
                    responseCode = "404",
                    description = "No passport events found for the part",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<PassportEventResponse> getPartHistory(
            @Parameter(description = "Part UUID")
            @PathVariable UUID partId) {
        return passportService.getPartHistory(partId);
    }
}
