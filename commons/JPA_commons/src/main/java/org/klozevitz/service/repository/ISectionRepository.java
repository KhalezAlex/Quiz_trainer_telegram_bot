package org.klozevitz.service.repository;

import org.klozevitz.entity.buisiness_entities.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ISectionRepository extends JpaRepository<Section, Long> {
    @Query(
            value = "SELECT COUNT(s) > 0 " +
                    "FROM section s " +
                    "WHERE s.number = :number",
            nativeQuery = true
    )
    boolean existsByNumber(@Param("number") int number);

}
