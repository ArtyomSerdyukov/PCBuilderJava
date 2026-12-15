package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.PowerUnit;

import java.util.List;

public interface PowerUnitRepository extends JpaRepository<PowerUnit, Long> {

    @Query("""
            select p from PowerUnit p
            where p.wattage > :totalPower
            order by p.wattage, p.title
            """)
    List<PowerUnit> findCompatible(@Param("totalPower") int totalPower);
}
