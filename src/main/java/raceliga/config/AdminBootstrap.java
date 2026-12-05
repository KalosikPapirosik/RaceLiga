package raceliga.config;

import jakarta.validation.Validator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import raceliga.dto.UserRegistrationDto;
import raceliga.services.AuthServiceImpl;

@Component
@ConditionalOnProperty(name = "app.bootstrap.admin.enabled", havingValue = "true")
public class AdminBootstrap implements CommandLineRunner {
    private final Environment environment;
    private final Validator validator;
    private final AuthServiceImpl authService;

    public AdminBootstrap(Environment environment, Validator validator, AuthServiceImpl authService) {
        this.environment = environment;
        this.validator = validator;
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        UserRegistrationDto form = new UserRegistrationDto();
        form.setUsername(environment.getRequiredProperty("app.bootstrap.admin.username"));
        form.setEmail(environment.getRequiredProperty("app.bootstrap.admin.email"));
        form.setFullname(environment.getProperty("app.bootstrap.admin.full-name", "Администратор курса"));
        form.setAge(environment.getProperty("app.bootstrap.admin.age", Integer.class, 30));
        form.setPassword(environment.getRequiredProperty("app.bootstrap.admin.password"));
        form.setConfirmPassword(form.getPassword());
        if (!validator.validate(form).isEmpty()) {
            throw new IllegalStateException("Проверьте ограничения начальной учётной записи администратора");
        }
        authService.createInitialAdmin(form);
    }
}