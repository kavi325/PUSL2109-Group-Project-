package com.circularloop.facility.security;

import com.circularloop.facility.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

public final class Auth {
    private Auth() {}

    /** The logged-in user, or null if nobody is logged in. */
    public static AuthUser user(HttpServletRequest request) {
        return (AuthUser) request.getAttribute(AuthFilter.ATTR);
    }

    /** Must be logged in AND have one of these roles, otherwise 401 / 403. */
    public static AuthUser require(HttpServletRequest request, String... roles) {
        AuthUser u = user(request);
        if (u == null) throw new ApiException(401, "Please log in first.");
        if (roles.length > 0 && !Arrays.asList(roles).contains(u.role())) {
            throw new ApiException(403, "Only " + String.join(" or ", roles) + " can do this.");
        }
        return u;
    }
}
