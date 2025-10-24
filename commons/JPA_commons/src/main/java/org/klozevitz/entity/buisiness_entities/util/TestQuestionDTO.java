package org.klozevitz.entity.buisiness_entities.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.klozevitz.entity.buisiness_entities.TestQuestion;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TestQuestionDTO {
    private int sectionNumber;
    private int number;
    private String question;
    private List<String> variants;
    private String image;

    public TestQuestionDTO(TestQuestion testQuestion) {
        this.sectionNumber = testQuestion.getSection().getNumber();
        this.number = testQuestion.getNumber();
        this.question = testQuestion.getQuestion();
        this.variants = testQuestion.getVariants();
        this.image = testQuestion.getImage();
    }
}
