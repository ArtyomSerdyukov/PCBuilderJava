package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.konfigurator.pc.domain.RamModule;

import java.util.List;

public interface RamModuleRepository extends JpaRepository<RamModule, Long> {

    List<RamModule> findByRamTypeOrderByTitleAsc(String ramType);
}
