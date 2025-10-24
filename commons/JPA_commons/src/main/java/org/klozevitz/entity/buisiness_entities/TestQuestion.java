package org.klozevitz.entity.buisiness_entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;
import org.klozevitz.entity.BaseEntity;

import javax.persistence.*;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
@Entity
@Table(name = "test_question")
public class TestQuestion extends BaseEntity {
    @Column(name = "number")
    private Integer number;
    @Column(name = "question")
    private String question;
    @Type(type = "jsonb")
    @Column(columnDefinition = "jsonb", name = "variants")
    private List<String> variants;
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "image")
    private String image;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "section", referencedColumnName = "id")
    private Section section;
}
