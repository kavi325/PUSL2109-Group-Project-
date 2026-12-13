# Analytics API Contract

The analytics service runs on port `8089`. All routes use the `/api/v1/summaries` base path (routed through the API Gateway on port `8080`).

## Endpoints

### List saved snapshots (Paginated)
`GET /api/v1/summaries?page=0&size=5`

Returns a paginated list of saved dashboard snapshots ordered from newest to oldest. Also used by the system health page.

### Get overview totals
`GET /api/v1/summaries/overview`

Polls active microservices for device, donation, component, repair, and recycling totals, falling back automatically to the latest saved snapshot if another service is offline.

```json
{
  "registered": 5,
  "donated": 1,
  "repaired": 1,
  "refurbished": 1,
  "harvested": 2,
  "recycled": 1,
  "liveData": false,
  "snapshotTime": "2026-12-13T10:30:00"
}
```

### Get reuse and recovery rates
`GET /api/v1/summaries/rates`

```json
{
  "totalDevices": 6,
  "reusedDevices": 5,
  "recycledDevices": 1,
  "reuseRatePercent": 83.3,
  "recycleRatePercent": 16.7,
  "materialRecoveryPercent": 63.5
}
```

### Get recycled material totals
`GET /api/v1/summaries/materials`

Returns `receivedKg` and `recoveredKg` per material category (`Metals`, `Plastics`, `Glass`, `Circuit Boards`, `Batteries`).

### Get recent daily activity
`GET /api/v1/summaries/activity?days=7`

`days` must be between `1` and `30` (otherwise returns `400 Bad Request`).

### Save a new snapshot
`POST /api/v1/summaries/snapshots`

Optional JSON body with `note` and optional count overrides. Saves current totals into `snapshots` and returns `201 Created`.

### Get one snapshot by ID
`GET /api/v1/summaries/snapshots/{id}`

Returns `200 OK` or `404 Not Found`.

## Error Response Shape

```json
{
  "status": 400,
  "message": "Days parameter must be between 1 and 30"
}
```
