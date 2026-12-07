package raceliga.service;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import raceliga.repositories.RaceSessionRepository;
import raceliga.services.DefaultRaceSessionServiceImpl;
import raceliga.services.RaceSessionService;
import raceliga.services.exceptions.RaceSessionAlreadyExistsException;
import raceliga.services.exceptions.RaceSessionNotFoundException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static raceliga.support.RaceFixtures.*;

@ExtendWith(MockitoExtension.class)
public class RaceServiceTest {
    @Mock RaceSessionRepository repository;

    @Test
    void duplicateNameDoesNotReachSave() {
        when(repository.existsByNameIgnoreCase("Acme")).thenReturn(true);
        RaceSessionService service = new DefaultRaceSessionServiceImpl(repository);
        assertThatThrownBy(() -> service.addRaceSession(form("Acme"))).isInstanceOf(RaceSessionAlreadyExistsException.class);
        verify(repository, never()).saveAndFlush(any());
    }
}
