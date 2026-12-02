package raceliga.web;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import raceliga.dto.UserRegistrationDto;
import raceliga.models.exceptions.RegistrationConflictException;
import raceliga.services.AuthService;

@Controller
@RequestMapping("/users")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @ModelAttribute("UserRegistrationDto")
    public UserRegistrationDto registrationForm() {return new UserRegistrationDto(); }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("userRegistrationDto") UserRegistrationDto form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ){
        if (bindingResult.hasErrors()){
            return "register";
        }

        try {
            authService.register(form);
        } catch (RegistrationConflictException e) {
            bindingResult.rejectValue(
                    e.getField(),
                    "registration.conflict",
                    e.getMessage()
            );
            return "register";
        } catch (DataIntegrityViolationException exception){
            bindingResult.reject("registration.conflict", "Учетная запись не создана, данные уже используются");
            return "register";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Учётная запись создана. Теперь войдите."
        );
        return "redirect:/users/login";
    }
    @GetMapping("/login")
    public String login(
            @RequestParam(required = false) String error,
            Model model
    ){
        model.addAttribute("badCredentials", error != null);
        return "login";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        model.addAttribute(
                "user",
                authService.getProfile(authentication.getName())
        );
        return "profile";
    }
}
