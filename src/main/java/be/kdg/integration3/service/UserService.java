package be.kdg.integration3.service;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.repository.UserRepository;
import be.kdg.integration3.security.CustomUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository repository;

    @Autowired
    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Attempting to load user with username: {}", username);

        AppUser user = repository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("User not found with username: {}", username);
                    return new UsernameNotFoundException("User not found with username: " + username);
                });

        logger.debug("User found: {}, Role: {}", user.getUsername(), user.getRole());
        return new CustomUserDetails(user);
    }


    public List<AppUser> getUserSuggestions(String query) {
        logger.debug("Fetching user suggestions for query: {}", query);
        return repository.findByUsernameContainingIgnoreCase(query);
    }

    public AppUser saveUserWithImage(AppUser appUser, MultipartFile profileImage) throws IOException {
        logger.debug("Attempting to save user with ID: {} and profile image.", appUser.getId());

        if (!profileImage.isEmpty()) {
            logger.debug("Profile image received: {}", profileImage.getOriginalFilename());

            // Validate the image type
            if (!profileImage.getContentType().startsWith("image/")) {
                logger.error("Invalid file type. Only image files are allowed.");
                throw new IllegalArgumentException("Invalid file type. Only image files are allowed.");
            }

            // Generate a unique filename based on the username and the original file name
            String fileName = appUser.getUsername() + "_" + profileImage.getOriginalFilename();
            logger.debug("Generated file name: {}", fileName);

            // Resolve the upload directory relative to the application root
            Path uploadPath = Paths.get(System.getProperty("user.dir"), "uploads", "images", "user").toAbsolutePath();
            logger.debug("Resolved upload path: {}", uploadPath);

            // Create the directory if it does not exist
            if (!Files.exists(uploadPath)) {
                logger.debug("Creating directory at: {}", uploadPath.toString());
                Files.createDirectories(uploadPath);
            }

            // Save the image to the file system
            Path destinationPath = uploadPath.resolve(fileName);
            logger.debug("Saving file to: {}", destinationPath.toString());
            profileImage.transferTo(destinationPath.toFile());

            // Set the relative file path in the user's profile (e.g., "uploads/images/user/filename.jpg")
            appUser.setProfileImagePath("/images/user/" + fileName);
            logger.debug("Profile image path set: {}", appUser.getProfileImagePath());
        } else {
            logger.warn("No profile image provided for user with ID: {}", appUser.getId());
        }

        // Save the user with the updated image path
        AppUser savedUser = repository.save(appUser);
        logger.debug("User saved with ID: {}", savedUser.getId());
        return savedUser;
    }

    public Optional<AppUser> getUserById(Long id) {
        logger.debug("Fetching user with ID: {}", id);
        return repository.findById(id);
    }

    public List<AppUser> findByUsernameContainingIgnoreCase(String username) {
        return repository.findByUsernameContainingIgnoreCase(username);
    }

    public Optional<AppUser> findByUsername(String username){
        return repository.findByUsername(username);
    }

    public AppUser save(AppUser appUser) {
        repository.save(appUser);
        return appUser;
    }
}
