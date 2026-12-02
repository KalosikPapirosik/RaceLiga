package raceliga.services;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raceliga.dto.UserRegistrationDto;
import raceliga.models.entities.User;
import raceliga.models.enums.UserRoles;
import raceliga.models.exceptions.RegistrationConflictException;
import raceliga.repositories.UserRepository;
import raceliga.repositories.UserRoleRepository;
import raceliga.views.UserProfileView;

import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService{
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, UserRoleRepository userRoleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void register(UserRegistrationDto userRegistrationDto) {
        registerWithRole(userRegistrationDto, UserRoles.USER);
    }

    @Override
    public UserProfileView getProfile(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        return new UserProfileView(
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAge()
        );
    }

    private void registerWithRole(UserRegistrationDto registrationDto, UserRoles role){
        if (registrationDto.getPassword().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72){
            throw new RegistrationConflictException("password", "Пароль должен занимать не более 72 байт UTF-8");
        }
        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            throw new RegistrationConflictException(
                    "confirmPassword",
                    "Пароли не совпадают"
            );
        }
        String username = registrationDto.getUsername().trim().toLowerCase(Locale.ROOT);
        String email = registrationDto.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new RegistrationConflictException(
                    "username",
                    "Это имя пользователя уже занято"
            );
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new RegistrationConflictException(
                    "email",
                    "Этот email уже зарегистрирован"
            );
        }

        var userRole = userRoleRepository.findRoleByName(role).orElseThrow();

        User user = new User(
                username,
                passwordEncoder.encode(registrationDto.getPassword()),
                email,
                registrationDto.getFullname().trim(),
                registrationDto.getAge()
        );

        user.setRoles(Set.of(userRole));

        userRepository.saveAndFlush(user);
    }

    @Transactional
    public void createInitialAdmin(UserRegistrationDto form) {
        if (!userRepository.existsByUsernameIgnoreCase(form.getUsername())) {
            registerWithRole(form, UserRoles.ADMIN);
        }
    }
}
