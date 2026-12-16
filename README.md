# CircularLoop

PUSL2109 Advanced Software Engineering group project (Group 13).

CircularLoop is an e-waste lifecycle platform. A user registers an old
laptop or phone, a collector picks it up, and the device is then repaired,
refurbished, donated, stripped for reusable components, or recycled. A
Digital Product Passport records the important events in the device's
journey. People can also browse donated devices and recovered components,
and contact the poster after logging in.

## Technology

- Java 21 and Spring Boot
- Spring Web, Spring Data JPA and Spring Security (BCrypt, HTTP Basic)
- MySQL 8, with a separate database for each service
- Spring Cloud Gateway (thin gateway, no service discovery)
- Plain HTML, CSS and JavaScript frontend in `simple-frontend/`
- Postman collections for API testing

## Services

| Service | Folder | Port | Database |
|---|---|---:|---|
| Device Registry | `services/device-service` | 8081 | `device_db` |
| Donation | `services/donation-service` | 8082 | `donation_db` |
| Component Exchange | `services/component-service` | 8083 | `component_db` |
| Collection | `services/collection-service` | 8084 | `collection_db` |
| Repair and Refurbishment | `services/repair-service` | 8085 | `repair_db` |
| Recycling | `services/recycling-service` | 8086 | `recycling_db` |
| Facility Management | `services/facility-service` | 8087 | `facility_db` |
| Digital Product Passport | `services/passport-service` | 8088 | `passport_db` |
| Analytics | `services/analytics-service` | 8089 | `analytics_db` |
| Login and Users | `services/auth-service` | 8090 | `auth_db` |
| API Gateway | `api-gateway` | 8080 | - |

Each service owns its own database. Services do not read each other's
databases directly; they are reached through their REST APIs, the gateway,
or the frontend.

## Running the system locally

You need JDK 21 and MySQL 8 running locally.

1. In each service's `src/main/resources/application.properties`, replace
   `your_password` with your own local MySQL password. Do not commit your
   real password.
2. Start each service from its own folder, for example:

   ```text
   cd services\device-service
   .\mvnw.cmd spring-boot:run
   ```

   Repeat for the other nine services, then start the gateway:

   ```text
   cd api-gateway
   .\mvnw.cmd spring-boot:run
   ```

3. Open `simple-frontend/index.html` in a browser.
4. Open the Health page in the frontend to check that all ten services
   are answering.

List endpoints use pagination, for example:

```text
GET http://localhost:8081/api/v1/devices?page=0&size=5
GET http://localhost:8080/api/v1/devices?page=0&size=5
```

The second request goes through the API gateway on port 8080.
