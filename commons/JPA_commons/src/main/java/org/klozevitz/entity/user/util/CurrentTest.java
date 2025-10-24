package org.klozevitz.entity.user.util;

import lombok.*;
import org.klozevitz.entity.buisiness_entities.util.TestQuestionDTO;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CurrentTest {
    private int section;
    private int startQuestionNumber;
    private int finishQuestionNumber;
    private int currentQuestionNumber;
    private List<TestQuestionDTO> testQuestions;
    private List<Boolean> answers;

    public boolean isRightAnswer(int answerIndex) {
        var currentQuestionVariants = testQuestions.get(currentQuestionNumber).getVariants();

        for (int i = 0; i < currentQuestionVariants.size(); i++) {
            if (currentQuestionVariants.get(i).endsWith(" +")) {
                return answerIndex == i;
            }
        }

        return false;
    }

    public void increaseCurrentQuestionNumber() {
        this.currentQuestionNumber++;
    }

    public boolean isTestOver() {
        return currentQuestionNumber < testQuestions.size() - 1;
    }
}
