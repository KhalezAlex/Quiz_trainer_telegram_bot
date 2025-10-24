package org.klozevitz.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.entity.buisiness_entities.Section;
import org.klozevitz.service.repository.ISectionRepository;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Log4j
@Service
@RequiredArgsConstructor
public class SectionService {
    @PersistenceContext
    private final EntityManager entityManager;
    private final ISectionRepository repo;

    public Section save(Section section) {
        return repo.save(section);
    }

    public List<Section> all() {
        return repo.findAll();
    }

    public boolean existsByNumber(int number) {
        return repo.existsByNumber(number);
    }

    public String findNameBySectionNumber(int sectionNumber) {
        try {
            return (String) entityManager
                    .createNativeQuery(
                            "SELECT s.name " +
                                    "FROM section s " +
                                    "WHERE s.number = :sectionNumber"
                    )
                    .setParameter("sectionNumber", sectionNumber)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
