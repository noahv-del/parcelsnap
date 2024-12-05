package be.kdg.integration3.service;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.repository.UserRepository;
import be.kdg.integration3.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository repository;

    private final String UPLOAD_DIR = "/static/images/user/";

    @Autowired
    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        // Wrap the AppUser in CustomUserDetails
        return new CustomUserDetails(user);
    }


    /**
     * Save a user's profile with the uploaded image.
     */
    public AppUser saveUserWithImage(AppUser appUser, MultipartFile profileImage) throws IOException {
        if (!profileImage.isEmpty()) {
            // Validate the image type
            if (!profileImage.getContentType().startsWith("image/")) {
                throw new IllegalArgumentException("Invalid file type. Only image files are allowed.");
            }

            // Generate a unique filename
            String fileName = appUser.getUsername() + "_" + profileImage.getOriginalFilename();

            // Create the directory if it does not exist
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Save the image to the file system
            File destinationFile = new File(UPLOAD_DIR + fileName);
            profileImage.transferTo(destinationFile);

            // Set the file path in the user's profile
            appUser.setProfileImagePath("/images/users/" + fileName);
        }

        // Save the user to the database
        return repository.save(appUser);
    }

    /**
     * Find a user by ID.
     */
    public Optional<AppUser> getUserById(Long id) {
        return repository.findById(id);
    }
}
