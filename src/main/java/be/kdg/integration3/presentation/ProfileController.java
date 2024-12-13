package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.security.CustomUserDetails;
import be.kdg.integration3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    @GetMapping("/{id}")
    public String getProfile(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails currentUser,
                             @RequestParam(value = "authToken", required = false) String authToken,
                             Model model) {
        if (!currentUser.getId().equals(id) || !authToken.equals(currentUser.getAuthenticationToken())) {
            return "redirect:/error?unauthorized=true";
        }

        AppUser user = userService.getUserById(id).orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/{id}/upload-image")
    public String uploadImage(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails currentUser,
                              @RequestParam("profileImage") MultipartFile profileImage,
                              @RequestParam("authToken") String authToken) {
        if (!currentUser.getId().equals(id) || !authToken.equals(currentUser.getAuthenticationToken())) {
            return "redirect:/error?unauthorized=true";
        }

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
