package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.konfigurator.pc.domain.Brand;

import java.util.List;
import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    List<Brand> findAllByOrderByTitleAsc();

    Optional<Brand> findBySlug(String slug);
}
