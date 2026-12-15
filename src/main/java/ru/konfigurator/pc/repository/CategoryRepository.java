package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.konfigurator.pc.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByTitleAsc();

    Optional<Category> findBySlug(String slug);
}
