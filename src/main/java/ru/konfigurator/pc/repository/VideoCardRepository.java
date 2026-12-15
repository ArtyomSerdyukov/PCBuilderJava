package ru.konfigurator.pc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.konfigurator.pc.domain.VideoCard;

import java.util.List;

public interface VideoCardRepository extends JpaRepository<VideoCard, Long> {

    @Query("""
            select v from VideoCard v
            where v.lengthMm <= :maxLength
            order by v.title
            """)
    List<VideoCard> findCompatible(@Param("maxLength") int maxLength);
}
