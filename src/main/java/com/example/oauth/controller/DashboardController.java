package com.example.oauth.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Slf4j
@RestController
public class DashboardController {

    @GetMapping("/")
    public Map<String, String> home() {
        log.info("Serving public home endpoint");
        return Map.of(
                "message", "Google OAuth2 login application",
                "loginUrl", "/oauth2/authorization/google"
        );
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@AuthenticationPrincipal OAuth2User oauthUser) {
        if (oauthUser == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "Authenticated OAuth2 user is required");
        }

        String name = getRequiredAttribute(oauthUser, "name");
        String email = getRequiredAttribute(oauthUser, "email");

        log.info("Serving dashboard for email={}", email);
        return Map.of(
                "name", name,
                "email", email
        );
    }

    private String getRequiredAttribute(OAuth2User oauthUser, String attributeName) {
        String attributeValue = oauthUser.getAttribute(attributeName);
        if (!StringUtils.hasText(attributeValue)) {
            throw new ResponseStatusException(BAD_REQUEST, "Missing OAuth2 attribute: " + attributeName);
        }
        return attributeValue;
    }
}
