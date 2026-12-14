package com.circularloop.passport.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PassportServiceImplTest {

    @Mock
    private PassportRepository passportRepository;

    @Mock
    private PassportEventRepository passportEventRepository;

    @InjectMocks
    private PassportServiceImpl passportService;

    private UUID passportId;
    private UUID deviceId;
    private Instant createdAt;

    @BeforeEach
    void setUp() {
        passportId = UUID.randomUUID();
        deviceId = UUID.randomUUID();
        createdAt = Instant.parse("2026-01-01T10:00:00Z");
    }

    @Test
    void createPassportCreatesPassportAndInitialRegisteredEvent() {
        Passport passport = passport(passportId, deviceId, createdAt);
        PassportEvent registered = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.REGISTERED,
                null,
                Instant.parse("2026-01-01T10:01:00Z"));
        when(passportRepository.existsByDeviceId(deviceId)).thenReturn(false);
        when(passportRepository.save(any(Passport.class))).thenReturn(passport);
        when(passportEventRepository.save(any(PassportEvent.class))).thenReturn(registered);
        when(passportEventRepository.findByPassportIdOrderByOccurredAtAsc(passportId))
                .thenReturn(List.of(registered));
        when(passportEventRepository.findTopByDeviceIdOrderByOccurredAtDesc(deviceId))
                .thenReturn(Optional.of(registered));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);

        PassportTimelineResponse response = passportService.createPassport(
                new CreatePassportRequest(deviceId, null, " ", null));

        assertEquals(passportId, response.passportId());
        assertEquals(deviceId, response.deviceId());
        assertEquals(PassportEventType.REGISTERED, response.latestEventType());
        assertFalse(response.closed());
        assertEquals(1, response.totalEvents());
        assertEquals(1, response.events().size());

        ArgumentCaptor<PassportEvent> eventCaptor =
                ArgumentCaptor.forClass(PassportEvent.class);
        verify(passportEventRepository).save(eventCaptor.capture());
        PassportEvent savedEvent = eventCaptor.getValue();
        assertEquals(PassportEventType.REGISTERED, savedEvent.getEventType());
        assertEquals("passport-service", savedEvent.getSource());
        assertEquals("Digital product passport created", savedEvent.getDescription());
        assertEquals(passport, savedEvent.getPassport());
    }

    @Test
    void createPassportConflictsWhenDeviceAlreadyHasPassport() {
        when(passportRepository.existsByDeviceId(deviceId)).thenReturn(true);

        assertThrows(
                PassportConflictException.class,
                () -> passportService.createPassport(
                        new CreatePassportRequest(deviceId, null, null, null)));

        verify(passportRepository, never()).save(any(Passport.class));
        verify(passportEventRepository, never()).save(any(PassportEvent.class));
    }

    @Test
    void appendEventAddsValidEventToExistingPassport() {
        Passport passport = passport(passportId, deviceId, createdAt);
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.of(passport));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);
        when(passportEventRepository.save(any(PassportEvent.class))).thenAnswer(invocation -> {
            PassportEvent saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", UUID.randomUUID());
            ReflectionTestUtils.setField(
                    saved, "occurredAt", Instant.parse("2026-01-02T10:00:00Z"));
            return saved;
        });

        PassportEventResponse response = passportService.appendEvent(
                deviceId,
                new AppendEventRequest(
                        PassportEventType.REPAIRED,
                        null,
                        null,
                        "repair-service",
                        "Device repaired"));

        assertNotNull(response.id());
        assertEquals(passportId, response.passportId());
        assertEquals(deviceId, response.deviceId());
        assertEquals(PassportEventType.REPAIRED, response.eventType());
        assertEquals("repair-service", response.source());

        ArgumentCaptor<PassportEvent> eventCaptor =
                ArgumentCaptor.forClass(PassportEvent.class);
        verify(passportEventRepository).save(eventCaptor.capture());
        assertEquals(PassportEventType.REPAIRED, eventCaptor.getValue().getEventType());
        assertEquals(passport, eventCaptor.getValue().getPassport());
    }

    @Test
    void appendRegisteredEventCreatesPassportWhenDeviceIsUnknown() {
        Passport passport = passport(passportId, deviceId, createdAt);
        PassportEvent registered = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.REGISTERED,
                null,
                Instant.parse("2026-01-01T10:01:00Z"));
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.empty());
        when(passportRepository.save(any(Passport.class))).thenReturn(passport);
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);
        when(passportEventRepository.save(any(PassportEvent.class))).thenReturn(registered);

        PassportEventResponse response = passportService.appendEvent(
                deviceId,
                new AppendEventRequest(PassportEventType.REGISTERED, null, null, null, null));

        assertEquals(PassportEventType.REGISTERED, response.eventType());
        verify(passportRepository).save(any(Passport.class));
        verify(passportEventRepository).save(any(PassportEvent.class));
    }

    @Test
    void appendNonRegisteredEventForUnknownDeviceThrowsNotFound() {
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.empty());

        assertThrows(
                PassportNotFoundException.class,
                () -> passportService.appendEvent(
                        deviceId,
                        new AppendEventRequest(
                                PassportEventType.REPAIRED, null, null, null, null)));

        verify(passportRepository, never()).save(any(Passport.class));
        verify(passportEventRepository, never()).save(any(PassportEvent.class));
    }

    @Test
    void appendEventConflictsWhenPassportIsClosed() {
        Passport passport = passport(passportId, deviceId, createdAt);
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.of(passport));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(true);

        assertThrows(
                PassportConflictException.class,
                () -> passportService.appendEvent(
                        deviceId,
                        new AppendEventRequest(
                                PassportEventType.REPAIRED, null, null, null, null)));

        verify(passportEventRepository, never()).save(any(PassportEvent.class));
    }

    @ParameterizedTest
    @EnumSource(
            value = PassportEventType.class,
            names = {"PART_LISTED", "PART_TRANSFERRED"})
    void appendPartEventWithoutPartIdIsInvalid(PassportEventType eventType) {
        Passport passport = passport(passportId, deviceId, createdAt);
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.of(passport));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);

        assertThrows(
                InvalidPassportEventException.class,
                () -> passportService.appendEvent(
                        deviceId,
                        new AppendEventRequest(eventType, null, null, null, null)));

        verify(passportEventRepository, never()).save(any(PassportEvent.class));
    }

    @Test
    void getTimelineByDeviceIdReturnsFullTimelineAndFilteredTimeline() {
        Passport passport = passport(passportId, deviceId, createdAt);
        PassportEvent registered = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.REGISTERED,
                null,
                Instant.parse("2026-01-01T10:01:00Z"));
        PassportEvent repaired = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.REPAIRED,
                null,
                Instant.parse("2026-01-02T10:01:00Z"));
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.of(passport));
        when(passportEventRepository.findByPassportIdOrderByOccurredAtAsc(passportId))
                .thenReturn(List.of(registered, repaired));
        when(passportEventRepository.findTopByDeviceIdOrderByOccurredAtDesc(deviceId))
                .thenReturn(Optional.of(repaired));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);

        PassportTimelineResponse full =
                passportService.getTimelineByDeviceId(deviceId, null);
        PassportTimelineResponse filtered =
                passportService.getTimelineByDeviceId(deviceId, PassportEventType.REPAIRED);

        assertEquals(2, full.totalEvents());
        assertEquals(2, full.events().size());
        assertEquals(PassportEventType.REPAIRED, full.latestEventType());
        assertFalse(full.closed());
        assertEquals(2, filtered.totalEvents());
        assertEquals(1, filtered.events().size());
        assertEquals(PassportEventType.REPAIRED, filtered.events().getFirst().eventType());
    }

    @Test
    void getTimelineByDeviceIdThrowsWhenDeviceIsMissing() {
        when(passportRepository.findByDeviceId(deviceId)).thenReturn(Optional.empty());

        assertThrows(
                PassportNotFoundException.class,
                () -> passportService.getTimelineByDeviceId(deviceId, null));
    }

    @Test
    void getPassportByIdReturnsTimeline() {
        Passport passport = passport(passportId, deviceId, createdAt);
        PassportEvent registered = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.REGISTERED,
                null,
                Instant.parse("2026-01-01T10:01:00Z"));
        when(passportRepository.findById(passportId)).thenReturn(Optional.of(passport));
        when(passportEventRepository.findByPassportIdOrderByOccurredAtAsc(passportId))
                .thenReturn(List.of(registered));
        when(passportEventRepository.findTopByDeviceIdOrderByOccurredAtDesc(deviceId))
                .thenReturn(Optional.of(registered));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);

        PassportTimelineResponse response = passportService.getPassportById(passportId);

        assertEquals(passportId, response.passportId());
        assertEquals(deviceId, response.deviceId());
        assertEquals(1, response.totalEvents());
        assertEquals(PassportEventType.REGISTERED, response.latestEventType());
    }

    @Test
    void getPassportByIdThrowsWhenMissing() {
        when(passportRepository.findById(passportId)).thenReturn(Optional.empty());

        assertThrows(
                PassportNotFoundException.class,
                () -> passportService.getPassportById(passportId));
    }

    @Test
    void getPartHistoryReturnsChronologicalEvents() {
        Passport passport = passport(passportId, deviceId, createdAt);
        UUID partId = UUID.randomUUID();
        PassportEvent listed = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.PART_LISTED,
                partId,
                Instant.parse("2026-01-01T10:01:00Z"));
        PassportEvent transferred = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.PART_TRANSFERRED,
                partId,
                Instant.parse("2026-01-02T10:01:00Z"));
        when(passportEventRepository.findByPartIdOrderByOccurredAtAsc(partId))
                .thenReturn(List.of(listed, transferred));

        List<PassportEventResponse> response = passportService.getPartHistory(partId);

        assertEquals(2, response.size());
        assertEquals(PassportEventType.PART_LISTED, response.getFirst().eventType());
        assertEquals(PassportEventType.PART_TRANSFERRED, response.getLast().eventType());
    }

    @Test
    void getPartHistoryThrowsWhenNoEventsExist() {
        UUID partId = UUID.randomUUID();
        when(passportEventRepository.findByPartIdOrderByOccurredAtAsc(partId))
                .thenReturn(List.of());

        assertThrows(
                PassportNotFoundException.class,
                () -> passportService.getPartHistory(partId));
    }

    @Test
    void listAllPassportsReturnsSummariesWithLatestClosedAndCount() {
        UUID secondPassportId = UUID.randomUUID();
        UUID secondDeviceId = UUID.randomUUID();
        Passport older = passport(
                passportId, deviceId, Instant.parse("2026-01-01T10:00:00Z"));
        Passport newer = passport(
                secondPassportId, secondDeviceId, Instant.parse("2026-02-01T10:00:00Z"));
        PassportEvent repaired = event(
                older,
                UUID.randomUUID(),
                PassportEventType.REPAIRED,
                null,
                Instant.parse("2026-01-02T10:00:00Z"));
        PassportEvent closed = event(
                newer,
                UUID.randomUUID(),
                PassportEventType.CLOSED,
                null,
                Instant.parse("2026-02-02T10:00:00Z"));
        when(passportRepository.findAll()).thenReturn(List.of(older, newer));
        when(passportEventRepository.findTopByDeviceIdOrderByOccurredAtDesc(deviceId))
                .thenReturn(Optional.of(repaired));
        when(passportEventRepository.findTopByDeviceIdOrderByOccurredAtDesc(secondDeviceId))
                .thenReturn(Optional.of(closed));
        when(passportEventRepository.existsByDeviceIdAndEventType(
                deviceId, PassportEventType.CLOSED)).thenReturn(false);
        when(passportEventRepository.existsByDeviceIdAndEventType(
                secondDeviceId, PassportEventType.CLOSED)).thenReturn(true);
        when(passportEventRepository.countByDeviceId(deviceId)).thenReturn(2L);
        when(passportEventRepository.countByDeviceId(secondDeviceId)).thenReturn(4L);

        List<PassportSummaryResponse> summaries = passportService.listAllPassports();

        assertEquals(2, summaries.size());
        assertEquals(secondPassportId, summaries.getFirst().passportId());
        assertEquals(PassportEventType.CLOSED, summaries.getFirst().latestEventType());
        assertTrue(summaries.getFirst().closed());
        assertEquals(4L, summaries.getFirst().eventCount());
        assertEquals(passportId, summaries.getLast().passportId());
        assertEquals(PassportEventType.REPAIRED, summaries.getLast().latestEventType());
        assertFalse(summaries.getLast().closed());
        assertEquals(2L, summaries.getLast().eventCount());
        assertNotNull(summaries.getLast().createdAt());
    }

    @Test
    void listEventsReturnsPageOrderedByOccurrenceDescending() {
        Passport passport = passport(passportId, deviceId, createdAt);
        PassportEvent event = event(
                passport,
                UUID.randomUUID(),
                PassportEventType.REPAIRED,
                null,
                Instant.parse("2026-01-02T10:00:00Z"));
        when(passportEventRepository.findAll(PageRequest.of(
                0, 5, Sort.by(Sort.Direction.DESC, "occurredAt"))))
                .thenReturn(new PageImpl<>(List.of(event), PageRequest.of(
                        0, 5, Sort.by(Sort.Direction.DESC, "occurredAt")), 1));

        Page<PassportEventResponse> response = passportService.listEvents(0, 5);

        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
        assertEquals(event.getId(), response.getContent().getFirst().id());
        assertEquals(PassportEventType.REPAIRED, response.getContent().getFirst().eventType());
        verify(passportEventRepository).findAll(PageRequest.of(
                0, 5, Sort.by(Sort.Direction.DESC, "occurredAt")));
    }

    @Test
    void listEventsReturnsEmptyPageWhenNoEventsExist() {
        PageRequest pageable = PageRequest.of(
                0, 5, Sort.by(Sort.Direction.DESC, "occurredAt"));
        when(passportEventRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        Page<PassportEventResponse> response = passportService.listEvents(0, 5);

        assertTrue(response.isEmpty());
        assertEquals(0, response.getTotalElements());
    }

    private Passport passport(UUID id, UUID device, Instant created) {
        Passport passport = new Passport(device);
        ReflectionTestUtils.setField(passport, "id", id);
        ReflectionTestUtils.setField(passport, "createdAt", created);
        return passport;
    }

    private PassportEvent event(
            Passport passport,
            UUID id,
            PassportEventType eventType,
            UUID partId,
            Instant occurredAt) {
        PassportEvent event = new PassportEvent(
                passport, passport.getDeviceId(), eventType, partId, null, null, null);
        ReflectionTestUtils.setField(event, "id", id);
        ReflectionTestUtils.setField(event, "occurredAt", occurredAt);
        return event;
    }
}
