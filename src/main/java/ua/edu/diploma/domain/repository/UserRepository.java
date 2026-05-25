package ua.edu.diploma.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.diploma.domain.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
