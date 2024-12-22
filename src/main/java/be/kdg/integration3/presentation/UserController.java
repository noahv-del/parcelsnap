package be.kdg.integration3.presentation;

import be.kdg.integration3.domain.AppUser;
import be.kdg.integration3.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserController {
    private final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/data/search-suggestions")
    public List<AppUser> getUserSuggestions(@RequestParam("query") String query) {
        logger.info("Received query: {}", query);
        return userService.getUserSuggestions(query);
    }
}

