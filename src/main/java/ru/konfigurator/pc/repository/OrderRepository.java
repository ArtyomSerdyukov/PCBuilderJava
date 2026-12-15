package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items"})
    @Query("select distinct o from Order o where o.user = :user order by o.createdAt desc")
    List<Order> findByUserWithItems(@Param("user") AppUser user);

    @EntityGraph(attributePaths = {"items"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);
}
