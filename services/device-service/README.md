# Device Registry Service

Stores registered devices and their lifecycle status.

- Port: 8081
- Database: `device_db`
- Base endpoint: `/api/v1/devices`
- Layers: controller, service, repository and model

Main endpoints:

- `GET /api/v1/devices?page=0&size=5&sortBy=id&dir=asc`
- `GET /api/v1/devices/{id}`
- `POST /api/v1/devices`
- `PUT /api/v1/devices/{id}`
- `PATCH /api/v1/devices/{id}/status`
- `DELETE /api/v1/devices/{id}`

The committed `application.properties` uses `your_password` as a placeholder.
Use the local MySQL password only on your own laptop and do not commit it.
