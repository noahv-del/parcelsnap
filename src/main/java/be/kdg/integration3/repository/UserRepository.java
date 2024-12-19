package be.kdg.integration3.repository;

import be.kdg.integration3.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser,Long> {
    //Optional<User> findById(Long id);
    Optional<AppUser> findByUsername(String username);

    @Query("SELECT u FROM AppUser u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:username AS string), '%'))")
    List<AppUser> findByUsernameContainingIgnoreCase(@Param("username") String username);
}
