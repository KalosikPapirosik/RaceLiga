package raceliga.services.exceptions;

public class RaceSessionAlreadyExistsException extends RuntimeException {
    public RaceSessionAlreadyExistsException(String message) {
        super("Гонка с названием " + message + " уже существует");
    }
}
