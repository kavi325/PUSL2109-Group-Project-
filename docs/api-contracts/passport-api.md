# Passport API contract

The passport service runs on port `8088`. All routes use the `/api/passports`
base path. UUID values are represented as JSON strings. Timestamps are ISO-8601
UTC strings.

## Endpoints

### List passport summaries

`GET /api/passports`

There is no request body. Response: `200 OK`.

```json
[
  {
    "passportId": "80000000-0000-0000-0000-000000000001",
    "deviceId": "10000000-0000-0000-0000-000000000001",
    "createdAt": "2026-01-01T10:00:00Z",
    "latestEventType": "RECYCLED",
    "closed": false,
    "eventCount": 9
  }
]
```

### Create a passport

`POST /api/passports`

Request:

```json
{
  "deviceId": "10000000-0000-0000-0000-000000000006",
  "actorId": "20000000-0000-0000-0000-000000000001",
  "source": "device-service",
  "description": "Device registered"
}
```

`deviceId` is required. `actorId`, `source`, and `description` are optional;
`source` is limited to 30 characters and `description` to 500 characters. A
successful request creates the passport and adds an initial `REGISTERED` event.
If `source` or `description` is missing or blank, the service uses
`passport-service` and `Digital product passport created`, respectively.

Response: `201 Created`

```json
{
  "passportId": "80000000-0000-0000-0000-000000000006",
  "deviceId": "10000000-0000-0000-0000-000000000006",
  "createdAt": "2026-01-01T10:00:00Z",
  "latestEventType": "REGISTERED",
  "closed": false,
  "totalEvents": 1,
  "events": [
    {
      "id": "90000000-0000-0000-0000-000000000001",
      "passportId": "80000000-0000-0000-0000-000000000006",
      "deviceId": "10000000-0000-0000-0000-000000000006",
      "eventType": "REGISTERED",
      "partId": null,
      "actorId": "20000000-0000-0000-0000-000000000001",
      "source": "device-service",
      "description": "Device registered",
      "occurredAt": "2026-01-01T10:00:00Z"
    }
  ]
}
```

### Get a passport by ID

`GET /api/passports/{passportId}`

There is no request body. Response: `200 OK`.

```json
{
  "passportId": "80000000-0000-0000-0000-000000000001",
  "deviceId": "10000000-0000-0000-0000-000000000001",
  "createdAt": "2026-01-01T10:00:00Z",
  "latestEventType": "RECYCLED",
  "closed": false,
  "totalEvents": 9,
  "events": [
    {
      "id": "90000000-0000-0000-0000-000000000001",
      "passportId": "80000000-0000-0000-0000-000000000001",
      "deviceId": "10000000-0000-0000-0000-000000000001",
      "eventType": "REGISTERED",
      "partId": null,
      "actorId": null,
      "source": "device-service",
      "description": "Dell Latitude 5490 registered",
      "occurredAt": "2026-01-01T10:00:00Z"
    }
  ]
}
```

The example shows one entry; the endpoint returns the full event list. A
missing passport returns `404 Not Found`.

### Get a device timeline

`GET /api/passports/device/{deviceId}`

Optional query parameter: `eventType` filters the events included in `events`;
`totalEvents`, `latestEventType`, and `closed` describe the full passport.

Example: `GET /api/passports/device/10000000-0000-0000-0000-000000000001?eventType=PART_LISTED`

There is no request body. Response: `200 OK`.

```json
{
  "passportId": "80000000-0000-0000-0000-000000000001",
  "deviceId": "10000000-0000-0000-0000-000000000001",
  "createdAt": "2026-01-01T10:00:00Z",
  "latestEventType": "RECYCLED",
  "closed": false,
  "totalEvents": 9,
  "events": [
    {
      "id": "90000000-0000-0000-0000-000000000006",
      "passportId": "80000000-0000-0000-0000-000000000001",
      "deviceId": "10000000-0000-0000-0000-000000000001",
      "eventType": "PART_LISTED",
      "partId": "30000000-0000-0000-0000-000000000001",
      "actorId": null,
      "source": "component-service",
      "description": "RAM listed on exchange",
      "occurredAt": "2026-01-01T10:00:00Z"
    }
  ]
}
```

A missing passport returns `404 Not Found`; an invalid UUID or event type
returns `400 Bad Request`.

### Append an event

`POST /api/passports/device/{deviceId}/events`

Request:

```json
{
  "eventType": "PART_LISTED",
  "partId": "30000000-0000-0000-0000-000000000001",
  "actorId": "20000000-0000-0000-0000-000000000001",
  "source": "component-service",
  "description": "RAM listed on exchange"
}
```

`eventType` is required. `partId`, `actorId`, `source`, and `description` are
optional unless a rule below requires `partId`.

Response: `201 Created`

```json
{
  "id": "90000000-0000-0000-0000-000000000002",
  "passportId": "80000000-0000-0000-0000-000000000001",
  "deviceId": "10000000-0000-0000-0000-000000000001",
  "eventType": "PART_LISTED",
  "partId": "30000000-0000-0000-0000-000000000001",
  "actorId": "20000000-0000-0000-0000-000000000001",
  "source": "component-service",
  "description": "RAM listed on exchange",
  "occurredAt": "2026-01-01T10:00:00Z"
}
```

A `REGISTERED` event can create a passport if one does not yet exist for the
device. Other event types for an unknown device return `404 Not Found`.
Appending after `CLOSED` returns `409 Conflict`.

### Get part history

`GET /api/passports/parts/{partId}/history`

There is no request body. Response: `200 OK`, an array of event objects in
chronological order.

```json
[
  {
    "id": "90000000-0000-0000-0000-000000000006",
    "passportId": "80000000-0000-0000-0000-000000000001",
    "deviceId": "10000000-0000-0000-0000-000000000001",
    "eventType": "PART_LISTED",
    "partId": "30000000-0000-0000-0000-000000000001",
    "actorId": null,
    "source": "component-service",
    "description": "RAM listed on exchange",
    "occurredAt": "2026-01-01T10:00:00Z"
  }
]
```

If the part has no events, the service returns `404 Not Found`.

## Allowed event types

Event values are exact UPPER_SNAKE_CASE strings:

`REGISTERED`, `DONATION_LISTED`, `DONATION_TRANSFERRED`,
`COLLECTION_REQUESTED`, `COLLECTION_COMPLETED`, `ASSESSED`, `REPAIR_STARTED`,
`REPAIRED`, `REFURBISHED`, `PARTS_HARVESTED`, `PART_LISTED`,
`PART_TRANSFERRED`, `SENT_TO_RECYCLING`, `RECYCLED`, `CLOSED`.

## Append-only and validation rules

- Events can be added but never updated or deleted. The API has no `PUT`,
  `PATCH`, or `DELETE` endpoints.
- A passport with a `CLOSED` event accepts no further events.
- `partId` is required for `PART_LISTED` and `PART_TRANSFERRED`.
- `source` may contain at most 30 characters; `description` may contain at most
  500 characters.

## Error response

Errors use the same JSON shape for `400 Bad Request`, `404 Not Found`, and
`409 Conflict`:

```json
{
  "status": 409,
  "message": "No events can be added after a passport is closed"
}
```

- `400`: invalid input, validation failure, malformed UUID, or unknown event
  type.
- `404`: passport or part history not found.
- `409`: duplicate passport, event after closure, or conflicting database
  data.
