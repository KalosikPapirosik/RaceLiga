package raceliga.mappers;

import org.junit.jupiter.api.Test;
import raceliga.dto.RaceSessionCreateRequest;
import raceliga.mapper.RaceSessionMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static raceliga.support.RaceFixtures.*;

public class RaceMapperTest {
    private final RaceSessionMapper mapper = new RaceSessionMapper();

    @Test
    void detailsPreserveIdentifierAndPrize(){
        var sourse = summary();
        var result = mapper.toDetailsResponse(sourse);
        assertThat(result.id()).isEqualTo(sourse.id());
        assertThat(result.prize()).isEqualByComparingTo(sourse.prize());
        assertThat(result.description()).isEqualTo(sourse.description());
        assertThat(result.name()).isEqualTo(sourse.name());
        assertThat(result.track()).isEqualTo(sourse.track());
    }

    @Test
    void requestNormalizationPrecedesConversion(){
        var request = new RaceSessionCreateRequest("Acme", "Moscow raceway", "Тестовая гонка", new BigDecimal("10000.00"));
        var result = mapper.toCommand(request);
        assertThat(result.getName()).isEqualTo("Acme");
        assertThat(result.getDescription()).isEqualTo("Тестовая гонка");
        assertThat(result.getPrize()).isEqualByComparingTo(new BigDecimal("10000.00"));
        assertThat(result.getTrack()).isEqualTo("Moscow raceway");
    }
}
