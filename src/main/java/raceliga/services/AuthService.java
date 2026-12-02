package raceliga.services;

import raceliga.dto.UserRegistrationDto;
import raceliga.views.UserProfileView;

public interface AuthService {
    void register(UserRegistrationDto userRegistrationDto);

    UserProfileView getProfile(String username);
}
