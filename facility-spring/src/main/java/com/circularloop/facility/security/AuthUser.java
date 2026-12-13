package com.circularloop.facility.security;

/** The logged-in person, read from the token. role: public, technician, collector, facility, admin */
public record AuthUser(String id, String role) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
