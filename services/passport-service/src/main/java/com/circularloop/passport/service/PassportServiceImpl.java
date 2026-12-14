package com.circularloop.passport.service;

import com.circularloop.passport.dto.AppendEventRequest;
import com.circularloop.passport.dto.CreatePassportRequest;
import com.circularloop.passport.dto.PassportEventResponse;
import com.circularloop.passport.dto.PassportSummaryResponse;
import com.circularloop.passport.dto.PassportTimelineResponse;
import com.circularloop.passport.exception.InvalidPassportEventException;
import com.circularloop.passport.exception.PassportConflictException;
import com.circularloop.passport.exception.PassportNotFoundException;
import com.circularloop.passport.model.Passport;
import com.circularloop.passport.model.PassportEvent;
import com.circularloop.passport.model.PassportEventType;
import com.circularloop.passport.repository.PassportEventRepository;
import com.circularloop.passport.repository.PassportRepository;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PassportServiceImpl implements PassportService {

    private static final String DEFAULT_SOURCE = "passport-service";
    private static final String DEFAULT_DESCRIPTION = "Digital product passport created";

    private final PassportRepository passportRepository;
    private final PassportEventRepository passportEventRepository;

    public PassportServiceImpl(
            PassportRepository passportRepository,
            PassportEventRepository passportEventRepository) {
        this.passportRepository = passportRepository;
        this.passportEventRepository = passportEventRepository;
    }

    @Override
    @Transactional
    public PassportTimelineResponse createPassport(CreatePassportRequest request) {
        if (passportRepository.existsByDeviceId(request.deviceId())) {
            throw new PassportConflictException(
                    "A passport for this device already exists");
        }

        Passport passport = passportRepository.save(new Passport(request.deviceId()));
        passportEventRepository.save(new PassportEvent(
                passport,
                request.deviceId(),
                PassportEventType.REGISTERED,
                null,
                request.actorId(),
                defaultIfBlank(request.source(), DEFAULT_SOURCE),
                defaultIfBlank(request.description(), DEFAULT_DESCRIPTION)));

        return buildTimeline(passport, null);
    }

    @Override
    @Transactional
    public PassportEventResponse appendEvent(UUID deviceId, AppendEventRequest request) {
        Passport passport = passportRepository.findByDeviceId(deviceId)
                .orElseGet(() -> {
                    if (request.eventType() != PassportEventType.REGISTERED) {
                        throw new PassportNotFoundException(
                                "Passport not found for this device");
                    }
                    return passportRepository.save(new Passport(deviceId));
                });

        if (passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)) {
            throw new PassportConflictException(
                    "No events can be added after a passport is closed");
        }

        if ((request.eventType() == PassportEventType.PART_LISTED
                || request.eventType() == PassportEventType.PART_TRANSFERRED)
                && request.partId() == null) {
            throw new InvalidPassportEventException(
                    "A part ID is required for part listing and transfer events");
        }

        PassportEvent event = passportEventRepository.save(new PassportEvent(
                passport,
                deviceId,
                request.eventType(),
                request.partId(),
                request.actorId(),
                request.source(),
                request.description()));

        return toEventResponse(event);
    }

    @Override
    @Transactional(readOnly = true)
    public PassportTimelineResponse getTimelineByDeviceId(
            UUID deviceId,
            PassportEventType eventTypeFilter) {
        Passport passport = passportRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new PassportNotFoundException(
                        "Passport not found for this device"));
        return buildTimeline(passport, eventTypeFilter);
    }

    @Override
    @Transactional(readOnly = true)
    public PassportTimelineResponse getPassportById(UUID passportId) {
        Passport passport = passportRepository.findById(passportId)
                .orElseThrow(() -> new PassportNotFoundException(
                        "Passport not found: " + passportId));
        return buildTimeline(passport, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PassportEventResponse> getPartHistory(UUID partId) {
        List<PassportEvent> events =
                passportEventRepository.findByPartIdOrderByOccurredAtAsc(partId);
        if (events.isEmpty()) {
            throw new PassportNotFoundException(
                    "No passport events found for this part");
        }
        return events.stream()
                .map(this::toEventResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PassportSummaryResponse> listAllPassports() {
        return passportRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Passport::getCreatedAt).reversed()
                        .thenComparing(Passport::getId))
                .map(this::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PassportEventResponse> listEvents(int page, int size) {
        return passportEventRepository.findAll(PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "occurredAt")))
                .map(this::toEventResponse);
    }

    private PassportTimelineResponse buildTimeline(
            Passport passport,
            PassportEventType eventTypeFilter) {
        List<PassportEvent> allEvents =
                passportEventRepository.findByPassportIdOrderByOccurredAtAsc(
                        passport.getId());
        List<PassportEventResponse> events = allEvents.stream()
                .filter(event -> eventTypeFilter == null
                        || event.getEventType() == eventTypeFilter)
                .map(this::toEventResponse)
                .toList();

        return new PassportTimelineResponse(
                passport.getId(),
                passport.getDeviceId(),
                passport.getCreatedAt(),
                latestEventType(passport.getDeviceId()),
                isClosed(passport.getDeviceId()),
                allEvents.size(),
                events);
    }

    private PassportSummaryResponse toSummaryResponse(Passport passport) {
        return new PassportSummaryResponse(
                passport.getId(),
                passport.getDeviceId(),
                passport.getCreatedAt(),
                latestEventType(passport.getDeviceId()),
                isClosed(passport.getDeviceId()),
                passportEventRepository.countByDeviceId(passport.getDeviceId()));
    }

    private PassportEventType latestEventType(UUID deviceId) {
        return passportEventRepository.findTopByDeviceIdOrderByOccurredAtDesc(deviceId)
                .map(PassportEvent::getEventType)
                .orElse(null);
    }

    private boolean isClosed(UUID deviceId) {
        return passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED);
    }

    private PassportEventResponse toEventResponse(PassportEvent event) {
        return new PassportEventResponse(
                event.getId(),
                event.getPassport().getId(),
                event.getDeviceId(),
                event.getEventType(),
                event.getPartId(),
                event.getActorId(),
                event.getSource(),
                event.getDescription(),
                event.getOccurredAt());
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
