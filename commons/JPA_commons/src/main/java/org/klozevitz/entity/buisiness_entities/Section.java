package org.klozevitz.entity.buisiness_entities;

import lombok.*;
import org.klozevitz.entity.BaseEntity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "section")
public class Section extends BaseEntity {
    @Column(name = "number")
    private Integer number;
    @Column(name = "name")
    private String name;
    @OneToMany(mappedBy = "section",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER)
    private List<TestQuestion> questionsPool = new ArrayList<>();

    public Section(String name) {
        this.name = name;
    }

    public void addQuestion(TestQuestion testQuestion) {
        questionsPool.add(testQuestion);
        testQuestion.setSection(this);
    }
}
