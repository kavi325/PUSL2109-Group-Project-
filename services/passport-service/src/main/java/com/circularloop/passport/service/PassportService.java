package com.circularloop.passport.service;

import com.circularloop.passport.dto.AppendEventRequest;
import com.circularloop.passport.dto.CreatePassportRequest;
import com.circularloop.passport.dto.PassportEventResponse;
import com.circularloop.passport.dto.PassportSummaryResponse;
import com.circularloop.passport.dto.PassportTimelineResponse;
import com.circularloop.passport.model.PassportEventType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;

public interface PassportService {

    PassportTimelineResponse createPassport(CreatePassportRequest request);

    PassportEventResponse appendEvent(UUID deviceId, AppendEventRequest request);

    PassportTimelineResponse getTimelineByDeviceId(
            UUID deviceId,
            PassportEventType eventTypeFilter);

    PassportTimelineResponse getPassportById(UUID passportId);

    List<PassportEventResponse> getPartHistory(UUID partId);

    List<PassportSummaryResponse> listAllPassports();

    Page<PassportEventResponse> listEvents(int page, int size);
}
