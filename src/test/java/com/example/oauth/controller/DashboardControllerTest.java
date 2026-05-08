package com.example.oauth.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

class DashboardControllerTest {

    private final DashboardController controller = new DashboardController();

    @Test
    void homeReturnsLoginMetadata() {
        Map<String, String> response = controller.home();

        assertThat(response)
                .containsEntry("message", "Google OAuth2 login application")
                .containsEntry("loginUrl", "/oauth2/authorization/google");
    }

    @Test
    void dashboardReturnsAuthenticatedUserAttributes() {
        Map<String, Object> response = controller.dashboard(oauthUser(Map.of(
                "email", "user@gmail.com",
                "name", "Ali Valiyev"
        )));

        assertThat(response)
                .containsEntry("email", "user@gmail.com")
                .containsEntry("name", "Ali Valiyev");
    }

    @Test
    void dashboardRejectsNullOAuthUser() {
        assertThatThrownBy(() -> controller.dashboard(null))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception ->
                        assertThat(exception.getStatusCode()).isEqualTo(UNAUTHORIZED));
    }

    @Test
    void dashboardRejectsMissingEmailAttribute() {
        assertThatThrownBy(() -> controller.dashboard(oauthUser(Map.of("name", "Ali Valiyev"))))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception ->
                        assertThat(exception.getStatusCode()).isEqualTo(BAD_REQUEST));
    }

    @Test
    void dashboardRejectsBlankNameAttribute() {
        assertThatThrownBy(() -> controller.dashboard(oauthUser(Map.of(
                "email", "user@gmail.com",
                "name", " "
        ))))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception ->
                        assertThat(exception.getStatusCode()).isEqualTo(BAD_REQUEST));
    }

    private OAuth2User oauthUser(Map<String, Object> attributes) {
        String nameAttributeKey = attributes.containsKey("email") ? "email" : "name";
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                nameAttributeKey
        );
    }
}
