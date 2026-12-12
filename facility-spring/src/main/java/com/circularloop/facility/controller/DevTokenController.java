package com.circularloop.facility.controller;

import com.circularloop.facility.exception.ApiException;
import com.circularloop.facility.security.JwtService;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** TESTING ONLY: makes a fake login token so you can test before Person 10 finishes login. */
@RestController
@ConditionalOnProperty(name = "app.dev-tokens", havingValue = "true")
public class DevTokenController {

    private static final Set<String> ROLES = Set.of("public", "technician", "collector", "facility", "admin");
    private final JwtService jwt;

    public DevTokenController(JwtService jwt) {
        this.jwt = jwt;
    }

    @GetMapping("/dev/token")
    public Map<String, String> token(@RequestParam(defaultValue = "admin") String role) {
        if (!ROLES.contains(role)) throw new ApiException(400, "role must be one of " + ROLES);
        return Map.of("role", role, "token", jwt.create("test-" + role, role));
    }
}
