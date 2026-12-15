package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.Motherboard;

import java.util.Collection;
import java.util.List;

public interface MotherboardRepository extends JpaRepository<Motherboard, Long> {

    @Query("""
            select m from Motherboard m
            where lower(m.socket) = lower(:socket)
              and lower(m.chipset) in :chipsets
            order by m.title
            """)
    List<Motherboard> findCompatible(@Param("socket") String socket,
                                     @Param("chipsets") Collection<String> chipsets);
}
