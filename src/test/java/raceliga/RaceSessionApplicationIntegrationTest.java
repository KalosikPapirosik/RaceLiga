package raceliga;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureDataSourceInitialization;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import raceliga.repositories.RaceSessionRepository;
import raceliga.repositories.UserRepository;
import raceliga.services.RaceSessionService;
import raceliga.support.TestContainersConfiguration;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static raceliga.support.RaceFixtures.*;


@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfiguration.class)
@Transactional
public class RaceSessionApplicationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired RaceSessionRepository races;
    @Autowired RaceSessionService service;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @Test
    void apiWriteIsVisibleInHtmlAndDatabase() throws Exception {
        mvc.perform(post("/api/races").with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isCreated());
        assertThat(races.findByNameIgnoreCase("Acme")).isPresent();
        mvc.perform(get("/races"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Acme")));
    }

    @Test
    @WithMockUser(roles = "USER")
    void serviceProxyRejectsForbiddenWrite(){
        assertThatThrownBy(() -> service.addRaceSession(form("Forbidden")))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(races.findByNameIgnoreCase("Forbidden")).isEmpty();
    }

    @Test
    void registrationEncodesPasswordAndIgnoresInjectedRole() throws Exception {
        String password = "Test-password-2026-only";
        mvc.perform(post("/users/register").with(csrf())
                        .param("username", "test-reader").param("email", "test-reader@example.test")
                        .param("fullname", "Тестовый Читатель").param("age", "25")
                        .param("password", password).param("confirmPassword", password)
                        .param("roles", "ADMIN"))
                .andExpect(status().is3xxRedirection());
        var user = users.findByUsernameIgnoreCase("test-reader").orElseThrow();
        assertThat(user.getPassword()).startsWith("{bcrypt}").isNotEqualTo(password);
        assertThat(encoder.matches(password, user.getPassword())).isTrue();
        assertThat(user.getRoles()).extracting(role -> role.getName().name()).containsExactly("USER");
        mvc.perform(post("/users/login").with(csrf())
                        .param("username", "test-reader").param("password", password))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/users/profile"));
        mvc.perform(post("/users/login").with(csrf())
                        .param("username", "test-reader").param("password", "Я".repeat(40)))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/users/login?error"));
    }

    @Test
    void passwordBeyondBcryptByteLimitHasFormError() throws Exception {
        mvc.perform(post("/users/register").with(csrf())
                        .param("username", "unicode-reader").param("email", "unicode@example.test")
                        .param("fullname", "Тестовый Читатель").param("age", "25")
                        .param("password", "Я".repeat(40)).param("confirmPassword", "Я".repeat(40)))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("userRegistrationDto", "password"));
        assertThat(users.findByUsernameIgnoreCase("unicode-reader")).isEmpty();
    }
}
