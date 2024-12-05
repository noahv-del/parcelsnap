package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    @Autowired
    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Display the profile page for a logged-in user.
     */
    @GetMapping("/{id}")
    public String getProfile(@PathVariable Long id, Model model) {
        // Fetch the user by ID
        AppUser user = userService.getUserById(id).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        return "profile";
    }

    /**
     * Handle profile image upload for a user.
     */
    @PostMapping("/{id}/upload-image")
    public String uploadImage(@PathVariable Long id, @RequestParam("profileImage") MultipartFile profileImage) {
        AppUser user = userService.getUserById(id).orElseThrow(() -> new RuntimeException("User not found"));

        if (!profileImage.isEmpty()) {
            try {
                userService.saveUserWithImage(user, profileImage);
            } catch (IOException e) {
                e.printStackTrace();
                return "redirect:/profile/" + id + "?error=true";
            }
        }

        return "redirect:/profile/" + id;
    }
}
