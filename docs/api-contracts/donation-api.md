# Donation API contract

The donation service runs on port `8082`. All routes use the `/api/donations`
base path. UUID values are represented as JSON strings. Timestamps are ISO-8601
UTC strings.

## Endpoints

### List open donation listings

`GET /api/donations/listings`

Optional query parameter: `pickupArea` filters open listings by pickup area
(case-insensitive substring match).

Example: `GET /api/donations/listings?pickupArea=Colombo`

There is no request body. Response: `200 OK`.

```json
[
  {
    "listingId": "20000000-0000-0000-0000-000000000001",
    "deviceId": "10000000-0000-0000-0000-000000000002",
    "donorId": "00000000-0000-0000-0000-0000000000a2",
    "description": "Working Samsung phone, free to a student.",
    "pickupArea": "Negombo",
    "status": "OPEN",
    "createdAt": "2026-01-01T10:00:00Z",
    "updatedAt": "2026-01-01T10:00:00Z"
  }
]
```

### Create a donation listing

`POST /api/donations/listings`

Request:

```json
{
  "deviceId": "10000000-0000-0000-0000-000000000006",
  "donorId": "20000000-0000-0000-0000-000000000001",
  "description": "Asus VivoBook laptop for student",
  "pickupArea": "Homagama"
}
```

All four fields (`deviceId`, `donorId`, `description`, `pickupArea`) are
required. A successful request creates the listing with status `OPEN` and
publishes a `DONATION_LISTED` event to the passport service when configured.

Response: `201 Created`

```json
{
  "listingId": "5b940ed3-ece4-4d60-885d-a1a506f3298c",
  "deviceId": "10000000-0000-0000-0000-000000000006",
  "donorId": "20000000-0000-0000-0000-000000000001",
  "description": "Asus VivoBook laptop for student",
  "pickupArea": "Homagama",
  "status": "OPEN",
  "createdAt": "2026-01-01T10:00:00Z",
  "updatedAt": "2026-01-01T10:00:00Z"
}
```

### Get a donation listing by ID

`GET /api/donations/listings/{listingId}`

There is no request body. Response: `200 OK` (returns the listing object). A
missing listing returns `404 Not Found`.

### Request a device from a listing

`POST /api/donations/listings/{listingId}/requests`

Request:

```json
{
  "requesterId": "33333333-3333-3333-3333-333333333333",
  "message": "Need for university project"
}
```

`requesterId` is required; `message` is optional. The requester cannot be the
listing's donor, and the listing must be in `OPEN` status. A successful request
creates a `PENDING` request and moves the listing to `REQUESTED`.

Response: `201 Created`

```json
{
  "requestId": "69d1ef04-00e4-4121-8672-1e08693abe58",
  "listingId": "5b940ed3-ece4-4d60-885d-a1a506f3298c",
  "requesterId": "33333333-3333-3333-3333-333333333333",
  "message": "Need for university project",
  "status": "PENDING",
  "createdAt": "2026-01-01T10:05:00Z",
  "updatedAt": "2026-01-01T10:05:00Z"
}
```

### Approve a donation request

`POST /api/donations/requests/{requestId}/approve`

Request:

```json
{
  "actorId": "20000000-0000-0000-0000-000000000001"
}
```

`actorId` must match the listing's `donorId`. Moves the request to `APPROVED`
and the listing to `APPROVED`. Response: `200 OK` (returns the updated
request object).

### Reject a donation request

`POST /api/donations/requests/{requestId}/reject`

Request:

```json
{
  "actorId": "20000000-0000-0000-0000-000000000001"
}
```

`actorId` must match the listing's `donorId`. Moves the request to `REJECTED`
and reopens the listing to `OPEN`. Response: `200 OK` (returns the updated
request object).

### Confirm device handover

`POST /api/donations/listings/{listingId}/handover`

Request:

```json
{
  "actorId": "20000000-0000-0000-0000-000000000001"
}
```

`actorId` must match the listing's `donorId`, and the listing must be in
`APPROVED` status. Moves the listing to `HANDED_OVER`, marks the approved
request `COMPLETED`, and publishes a `DONATION_TRANSFERRED` event to the
passport service when configured. Response: `200 OK` (returns the updated
listing object).

### Cancel a donation listing

`POST /api/donations/listings/{listingId}/cancel`

Request:

```json
{
  "actorId": "20000000-0000-0000-0000-000000000001"
}
```

`actorId` must match the listing's `donorId`. Allowed while the listing is
`OPEN` or `REQUESTED` (cancelling any pending request). Moves the listing to
`CANCELLED`. Response: `200 OK` (returns the updated listing object).

## Allowed statuses

Status values are exact UPPER_SNAKE_CASE strings:

- **Listing statuses:** `OPEN`, `REQUESTED`, `APPROVED`, `HANDED_OVER`, `CANCELLED`
- **Request statuses:** `PENDING`, `APPROVED`, `REJECTED`, `COMPLETED`, `CANCELLED`

## Lifecycle and validation rules

- Only one active listing is allowed per `deviceId` at a time (`OPEN`,
  `REQUESTED`, or `APPROVED`).
- Donors cannot request their own listings (`requesterId` must differ from
  `donorId`).
- State-changing donor actions (`approve`, `reject`, `handover`, `cancel`)
  require `actorId` to match the listing's `donorId`.
- `HANDED_OVER` and `CANCELLED` are terminal listing states.

## Error response

Errors use the same JSON shape for `400 Bad Request`, `404 Not Found`, and
`409 Conflict`:

```json
{
  "status": 409,
  "message": "Listing is not open for requests"
}
```

- `400`: invalid input, validation failure, or malformed UUID.
- `404`: donation listing or donation request not found.
- `409`: duplicate active listing for device, unauthorized actor, or invalid
  lifecycle state transition.