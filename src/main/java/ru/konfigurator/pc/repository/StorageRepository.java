package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.konfigurator.pc.domain.Storage;

import java.util.List;

public interface StorageRepository extends JpaRepository<Storage, Long> {

    List<Storage> findAllByOrderByTitleAsc();
}
