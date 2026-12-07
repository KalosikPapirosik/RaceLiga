package raceliga.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import raceliga.config.JpaAuditingConfiguration;
import raceliga.support.TestContainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static raceliga.support.RaceFixtures.*;

@DataJpaTest
@Import({TestContainersConfiguration.class, JpaAuditingConfiguration.class})
public class RaceRepositoryTest {
    @Autowired RaceSessionRepository repository;
    @Autowired JdbcTemplate jdbc;

    @Test
    void migrationsAndSeedAreAvailable() {
        assertThat(repository.findByNameIgnoreCase("Moscow GT cup")).isPresent();
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where success", Integer.class))
                .isEqualTo(3);
    }

    @Test
    void databaseRejectsCaseInsensitiveDuplicate() {
        repository.saveAndFlush(entity("Distinct Race"));
        assertThatThrownBy(() -> repository.saveAndFlush(entity("distinct Race")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

}
