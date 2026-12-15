package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.CpuCooler;

import java.util.List;

public interface CpuCoolerRepository extends JpaRepository<CpuCooler, Long> {

    @Query("""
            select c from CpuCooler c
            where c.heightMm <= :maxHeight
              and lower(c.socketSupport) like lower(concat('%', :socket, '%'))
            order by c.title
            """)
    List<CpuCooler> findCompatible(@Param("socket") String socket,
                                   @Param("maxHeight") int maxHeight);
}
