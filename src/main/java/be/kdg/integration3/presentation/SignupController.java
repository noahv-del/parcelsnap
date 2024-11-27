package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.User;
import be.kdg.integration3.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/signup")
public class SignupController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SignupController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public String registerUser(@RequestBody SignupRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        if ("store_owner".equalsIgnoreCase(request.getType())) {
            user.setRole("ROLE_STORE_OWNER");
            user.setStoreName(request.getStoreName()); // Required for store owners
        } else if ("customer".equalsIgnoreCase(request.getType())) {
            user.setRole("ROLE_CUSTOMER");
        } else {
            return "Invalid user type";
        }

        userRepository.save(user);
        return "User registered successfully!";
    }
}
