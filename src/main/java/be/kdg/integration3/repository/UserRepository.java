package be.kdg.integration3.repository;

import be.kdg.integration3.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser,Long> {
    //Optional<User> findById(Long id);
    Optional<AppUser> findByUsername(String username);
}
