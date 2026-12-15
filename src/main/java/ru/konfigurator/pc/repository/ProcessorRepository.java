package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.konfigurator.pc.domain.Processor;

import java.util.List;

public interface ProcessorRepository extends JpaRepository<Processor, Long> {

    List<Processor> findAllByOrderByTitleAsc();
}
