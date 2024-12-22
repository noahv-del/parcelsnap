package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.repository.UserRepository;
import be.kdg.integration3.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegistrationController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    public RegistrationController(UserService service, PasswordEncoder passwordEncoder){
        this.userService = service;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping(value = "/register",consumes = "application/json")
    public AppUser createUser(@RequestBody AppUser user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userService.save(user);
    }
}
