package raceliga.dto;

import jakarta.validation.constraints.*;

public class UserRegistrationDto {

    @NotBlank(message = "Верните имя пользователя")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть больше 3 и меньше 50")
    private String username;

    @NotBlank(message = "Введите полное имя")
    @Size(min = 3, max = 200, message = "Полное имя должна быть в диапазоне между 3 и 200")
    private String fullname;

    @NotBlank(message = "Введите email")
    @Email(message = "Введите коректный емайл")
    @Size(min = 3, max = 255, message = "email должен быть в диапазоне между 3 и 255")
    private String email;

    @Min(value = 18, message = "Возраст должен быть не меньше 18 лет")
    @Max(value = 150, message = "Возраст должен быть не больше 150 лет")
    private int age;

    @NotBlank(message = "Введите пароль")
    @Size(min = 8, max = 64, message = "Пароль должен содержать от 8 до 64 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    @Size(max = 64, message = "Не более 64 символов")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username == null ? null : username.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname == null ? null : fullname.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
