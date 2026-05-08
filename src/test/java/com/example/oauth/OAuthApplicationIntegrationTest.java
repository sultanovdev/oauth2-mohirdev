package com.example.oauth;

import com.example.oauth.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "GOOGLE_CLIENT_ID=test-client-id",
        "GOOGLE_CLIENT_SECRET=test-client-secret",
        "MAIL_USERNAME=test-mail-user",
        "MAIL_PASSWORD=test-mail-password"
})
@AutoConfigureMockMvc
class OAuthApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmailService emailService;

    @Test
    void homeEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", equalTo("Google OAuth2 login application")))
                .andExpect(jsonPath("$.loginUrl", equalTo("/oauth2/authorization/google")));

        verifyNoInteractions(emailService);
    }

    @Test
    void loginEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void dashboardRedirectsUnauthenticatedUsersToOAuth2Login() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/oauth2/authorization/google"));
    }

    @Test
    void dashboardReturnsAuthenticatedOAuth2User() throws Exception {
        mockMvc.perform(get("/dashboard").with(oauth2Login()
                        .attributes(attributes -> {
                            attributes.put("email", "user@gmail.com");
                            attributes.put("name", "Ali Valiyev");
                        })))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", equalTo("user@gmail.com")))
                .andExpect(jsonPath("$.name", equalTo("Ali Valiyev")));
    }

    @Test
    void dashboardRejectsAuthenticatedOAuth2UserWithMissingRequiredAttribute() throws Exception {
        mockMvc.perform(get("/dashboard").with(oauth2Login()
                        .attributes(attributes -> attributes.remove("name"))))
                .andExpect(status().isBadRequest());
    }
}
