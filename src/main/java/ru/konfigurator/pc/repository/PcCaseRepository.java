package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.PcCase;

import java.util.List;

public interface PcCaseRepository extends JpaRepository<PcCase, Long> {

    @Query("""
            select c from PcCase c
            where lower(c.formFactor) = 'all' or lower(c.formFactor) = lower(:formFactor)
            order by c.title
            """)
    List<PcCase> findCompatible(@Param("formFactor") String formFactor);
}
