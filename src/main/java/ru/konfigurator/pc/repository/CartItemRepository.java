package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.CartItem;
import ru.konfigurator.pc.domain.Product;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = {"product", "product.category", "product.brand"})
    @Query("select ci from CartItem ci where ci.user = :user order by ci.id")
    List<CartItem> findByUserWithProduct(@Param("user") AppUser user);

    Optional<CartItem> findByUserAndProduct(AppUser user, Product product);

    void deleteByUser(AppUser user);

    long countByUser(AppUser user);
}
