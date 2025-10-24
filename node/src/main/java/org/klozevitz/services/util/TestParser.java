package org.klozevitz.services.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.entity.buisiness_entities.TestQuestion;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Log4j
@Service
@RequiredArgsConstructor
public class TestParser {
    public List<TestQuestion> sectionQuestions(BufferedReader br, int sectionNumber) throws IOException {
        String buffer;
        List<TestQuestion> questions = new ArrayList<>();

        while ((buffer = br.readLine()) != null) {
            if (matchesQuestion(sectionNumber, buffer)) {
                questions.add(parseTestQuestion(br, buffer));
            }
        }

        return questions;
    }

    private TestQuestion parseTestQuestion(BufferedReader br, String questionString) throws IOException {
        var question = extractQuestion(questionString);
        var testQuestion = TestQuestion.builder()
                .question(question)
                .number(fractionalPartAsInt(questionString.split(" ")[0]))
                .variants(new ArrayList<>())
                .build();
        String buffer;

        while ((buffer = br.readLine()) != null && !buffer.isEmpty()) {
            if (matchesVariant(buffer)) {
                testQuestion.getVariants().add(buffer);
            }
        }

        return testQuestion;
    }

    private boolean matchesQuestion(int section, String testString) {
        var pattern = String.format("^%d\\.\\d+ [^\\r\\n]+$", section);
        var regex = Pattern.compile(pattern);
        var matcher = regex.matcher(testString);
        return matcher.matches();
    }

    private boolean matchesVariant(String testString) {
        var pattern = "^[1-9]\\. [^\\r\\n]+$";
        var regex = Pattern.compile(pattern);
        var matcher = regex.matcher(testString);
        return matcher.matches();
    }

    private int fractionalPartAsInt(String numberStr) {
        var dotIndex = numberStr.indexOf('.');
        if (dotIndex != -1 && dotIndex < numberStr.length() - 1) {
            var fractionalPart = numberStr.substring(dotIndex + 1);
            return Integer.parseInt(fractionalPart);
        }
        return 0;
    }

    public static String extractQuestion(String input) {
        if (input == null || input.trim().isEmpty()) {
            return input;
        }

        String regex = "^\\d+(\\.\\d+)?\\s+";
        String question = input.replaceFirst(regex, "");

        return question.trim();
    }
}
