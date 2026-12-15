# Auth Service

Handles user registration, login checks, roles, profile details, admin user management and listing photo uploads.

- Port: 8090
- Database: `auth_db`
- Main endpoints: `/auth/register`, `/auth/me`, `/api/v1/users`, `/api/v1/uploads`

Passwords are stored with BCrypt. Before running the service, set the MySQL password in `src/main/resources/application.properties`.
