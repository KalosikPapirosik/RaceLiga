package raceliga.web;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import raceliga.config.AppSecurityConfiguration;
import raceliga.config.SecurityErrorHandler;
import raceliga.mapper.RaceSessionMapper;
import raceliga.repositories.UserRepository;
import raceliga.services.RaceSessionService;
import raceliga.services.exceptions.RaceSessionNotFoundException;
import raceliga.web.api.RaceSessionRestController;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static raceliga.support.RaceFixtures.*;

import java.util.List;

import static org.mockito.Mockito.when;
import static raceliga.support.RaceFixtures.*;

@WebMvcTest({RaceSessionController.class, RaceSessionRestController.class})
@Import({AppSecurityConfiguration.class, SecurityErrorHandler.class, RaceSessionMapper.class})
public class RaceSessionWebTest {
    @Autowired MockMvc mvc;
    @MockitoBean RaceSessionService service;
    @MockitoBean UserRepository users;

    @Test
    void htmlUsesExpectedModelAndTemplate() throws Exception{
        when(service.allRaces()).thenReturn(List.of(summary()));
        mvc.perform(get("/races"))
                .andExpect(status().isOk())
                .andExpect(view().name("races-all"))
                .andExpect(model().attributeExists("racesInfos"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Acme")));
    }

    @Test
    void apiUsesPageContractAndStableSort() throws Exception {
        when(service.allRacesPaginated(any(Pageable.class)))
                .thenAnswer(call -> new PageImpl<>(List.of(summary()), call.getArgument(0), 1));
        mvc.perform(get("/api/races").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Acme"))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
        verify(service).allRacesPaginated(ArgumentMatchers.argThat(page ->
                page.getPageSize() == 1 && page.getSort().getOrderFor("id") != null));
    }

    @Test
    void invalidPageStopsBeforeService() throws Exception {
        mvc.perform(get("/api/races").param("size", "101"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void missingRaceHasJson404() throws Exception {
        when(service.raceDetails(summary().id())).thenThrow(new RaceSessionNotFoundException("absent"));
        mvc.perform(get("/api/races/{id}", summary().id()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RACE_NOT_FOUND"));
    }

    @Test
    void adminCreatesResourceWithLocation() throws Exception {
        when(service.addRaceSession(any())).thenReturn(summary());
        mvc.perform(post("/api/races").with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/races/" + summary().id()))
                .andExpect(jsonPath("$.id").value(summary().id().toString()));
    }

    @Test
    void invalidPrizeHasFieldErrorAndDoesNotWrite() throws Exception {
        mvc.perform(post("/api/races").with(user("admin").roles("ADMIN")).with(csrf())
                        .contentType("application/json").content(json().replace("10000.00", "0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.prize").value("Бюджет должен быть больше нуля"));
        verify(service, never()).addRaceSession(any());
    }

    @Test
    void anonymousWithCsrfStillNeedsAuthentication() throws Exception {
        mvc.perform(post("/api/races").with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(service);
    }

    @Test
    void userWithCsrfStillNeedsAdminRole() throws Exception {
        mvc.perform(post("/api/races").with(user("reader").roles("USER")).with(csrf())
                        .contentType("application/json").content(json()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        verifyNoInteractions(service);
    }

    @Test
    void adminWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/api/races").with(user("admin").roles("ADMIN"))
                        .contentType("application/json").content(json()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_REJECTED"));
        verifyNoInteractions(service);
    }

    @Test
    void deleteHasNoResponseBody() throws Exception {
        mvc.perform(delete("/api/races/{id}", summary().id())
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(service).removeRaceSession(summary().id());
    }
}
