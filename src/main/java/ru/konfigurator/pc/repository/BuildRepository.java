package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.Build;

import java.util.List;
import java.util.Optional;

public interface BuildRepository extends JpaRepository<Build, Long> {

    @EntityGraph(attributePaths = {"items"})
    @Query("select distinct b from Build b where b.user = :user order by b.createdAt desc")
    List<Build> findByUserWithItems(@Param("user") AppUser user);

    @EntityGraph(attributePaths = {"items"})
    @Query("select b from Build b where b.id = :id")
    Optional<Build> findByIdWithItems(@Param("id") Long id);
}
