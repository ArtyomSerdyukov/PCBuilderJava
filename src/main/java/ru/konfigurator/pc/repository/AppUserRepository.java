package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.konfigurator.pc.domain.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
