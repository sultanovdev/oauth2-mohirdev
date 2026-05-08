package com.example.oauth.handler;

import com.example.oauth.service.EmailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class OAuth2LoginSuccessHandlerTest {

    @Mock
    private EmailService emailService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private OAuth2LoginSuccessHandler successHandler;

    @Test
    void onAuthenticationSuccessSendsNotificationAndRedirectsToDashboard() throws ServletException, IOException {
        OAuth2AuthenticationToken authentication = oauth2Authentication(Map.of(
                "email", "user@gmail.com",
                "name", "Ali Valiyev"
        ));

        successHandler.onAuthenticationSuccess(request, response, authentication);

        verify(emailService).sendLoginNotification("user@gmail.com", "Ali Valiyev");
        verify(response).sendRedirect("/dashboard");
    }

    @Test
    void onAuthenticationSuccessDelegatesMissingAttributesToEmailServiceValidation() throws ServletException, IOException {
        OAuth2AuthenticationToken authentication = oauth2Authentication(Map.of(
                "email", "user@gmail.com"
        ));

        successHandler.onAuthenticationSuccess(request, response, authentication);

        verify(emailService).sendLoginNotification("user@gmail.com", null);
        verify(response).sendRedirect("/dashboard");
    }

    @Test
    void onAuthenticationSuccessRejectsNonOAuth2Authentication() {
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.unauthenticated(
                "user",
                "password"
        );

        assertThatThrownBy(() -> successHandler.onAuthenticationSuccess(request, response, authentication))
                .isInstanceOf(ServletException.class)
                .hasMessageContaining("OAuth2 authentication is required");

        verifyNoInteractions(emailService);
    }

    private OAuth2AuthenticationToken oauth2Authentication(Map<String, Object> attributes) {
        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        OAuth2User oauthUser = new DefaultOAuth2User(authorities, attributes, "email");
        return new OAuth2AuthenticationToken(oauthUser, authorities, "google");
    }
}
