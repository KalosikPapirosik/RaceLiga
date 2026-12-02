package raceliga.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import raceliga.repositories.UserRepository;
import raceliga.services.AppUserDetailsService;

@Configuration
@EnableMethodSecurity
public class AppSecurityConfiguration {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityErrorHandler errors) throws Exception{
        http.authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/css/**", "/favicon.ico", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/companies/add", "/companies/*/edit").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/employees/add").hasAnyRole("MODERATOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/companies", "/companies/*", "/companies/*/delete").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/employees/add").hasAnyRole("MODERATOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/companies").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/companies/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/companies/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/", "/companies/**", "/employees/**", "/api/companies/**",
                                "/users/login", "/users/register", "/api/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/users/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/users/profile").authenticated()
                        .anyRequest().denyAll())
                .formLogin(form -> form.loginPage("/users/login").loginProcessingUrl("/users/login")
                        .defaultSuccessUrl("/users/profile", false).failureUrl("/users/login?error").permitAll())
                .logout(logout -> logout.logoutUrl("/users/logout").logoutSuccessUrl("/")
                        .invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(errors).accessDeniedHandler(errors));
        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository repository) {
        return new AppUserDetailsService(repository);
    }
}
