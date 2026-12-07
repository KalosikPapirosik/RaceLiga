package raceliga.support;

import raceliga.dto.AddRaceSessionDTO;
import raceliga.model.RaceSessionSummary;
import raceliga.models.entities.RaceSession;
import raceliga.models.entities.Racer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

public final class RaceFixtures {
    private RaceFixtures(){}

    public static AddRaceSessionDTO form(String name){
            AddRaceSessionDTO addRaceSessionDTO = new AddRaceSessionDTO();
            addRaceSessionDTO.setName(name);
            addRaceSessionDTO.setTrack("Moscow raceway");
            addRaceSessionDTO.setPrize(new BigDecimal(10000));
            addRaceSessionDTO.setDescription("Тестовая гонка дто");
            return addRaceSessionDTO;
    }

    public static RaceSession entity(String name){
        RaceSession raceSession = new RaceSession();
        raceSession.setName(name);
        raceSession.setTrack("Moscow raceway");
        raceSession.setDescription("Тестовая гонка сущность");
        raceSession.setPrize(new BigDecimal(10000));
        raceSession.setRacers(new ArrayList<Racer>());
        return raceSession;
    }

    public static RaceSessionSummary summary(){
        return new RaceSessionSummary(UUID.fromString("33333333-3333-4333-8333-333333333333"), "Acme", "Moscow raceway", "Тестовая гонка", new BigDecimal(10000));
    }

    public static String json() {
        return """
                {"name":"Acme","track":"Moscow raceway",
                 "description":"Тестовая гонка","prize":10000.00}
                """;
    }
}
