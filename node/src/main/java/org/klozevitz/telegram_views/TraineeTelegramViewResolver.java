package org.klozevitz.telegram_views;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.MessageUtil;
import org.klozevitz.entity.buisiness_entities.util.TestQuestionDTO;
import org.klozevitz.entity.user.util.CurrentTest;
import org.klozevitz.util.PhotoMessageDTO;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.polls.SendPoll;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.io.ByteArrayInputStream;
import java.util.*;

@Log4j
@Service
@RequiredArgsConstructor
public class TraineeTelegramViewResolver {
    private final MessageUtil messageUtil;


    /**
     * Первое приветственное сообщение для админа
     * TraineeView.WELCOME_VIEW
     */
    public SendMessage welcomeView(Update update) {
        var message = "Вы находитесь на главной странице TRAINEE чат-бота.";
        var answer = messageUtil.blankAnswer(update);
        var registeredWelcomeViewKeyboardMarkup = welcomeViewKeyboardMarkup();

        answer.setText(message);
        answer.setReplyMarkup(registeredWelcomeViewKeyboardMarkup);

        return answer;
    }

    private InlineKeyboardMarkup welcomeViewKeyboardMarkup() {
        var keyboard = new InlineKeyboardMarkup();
        var row = List.of(
                button("ИЗУЧЕНИЕ МАТЕРИАЛА", "/section_info_choice_view"),
                button("ТЕСТИРОВАНИЕ", "/test_type_choice_view")
        );
        var keyboardRows = List.of(row);

        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * Вью выбора типа тестирования (по секциям вопросов или случайный билет)
     * TraineeView.TEST_TYPE_CHOICE_VIEW
     */
    public SendMessage testTypeChoiceView(Update update) {
        var message = "Вы находитесь на главной странице TRAINEE чат-бота.";
        var answer = messageUtil.blankAnswer(update);
        var testTypeChoiceViewKeyboardMarkup = testTypeChoiceViewKeyboardMarkup();

        answer.setText(message);
        answer.setReplyMarkup(testTypeChoiceViewKeyboardMarkup);

        return answer;
    }

    private InlineKeyboardMarkup testTypeChoiceViewKeyboardMarkup() {
        var keyboard = new InlineKeyboardMarkup();
        var row = List.of(
                button("ТРЕНИРОВКА", "/test_section_choice_view"),
                button("ТЕСТИРОВАНИЕ", "/test_start_view")
        );
        var homepageKeyboardRow = homepageKeyboardRow();
        var keyboardRows = List.of(
                row,
                homepageKeyboardRow
        );

        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * Вью выбора секции для тренировки тестирования
     * TraineeView.TEST_SECTION_CHOICE_VIEW
     */
    public SendMessage testSectionChoiceView(Update update, Map<Integer, String> sections) {
        var message = "меню выбора секции вопросов для тестирования";
        var answer = messageUtil.blankAnswer(update);
        var testSectionChoiceViewKeyboardMarkup = testSectionChoiceViewKeyboardMarkup(sections);

        answer.setText(message);
        answer.setReplyMarkup(testSectionChoiceViewKeyboardMarkup);

        return answer;
    }

    private InlineKeyboardMarkup testSectionChoiceViewKeyboardMarkup(Map<Integer, String> sections) {
        var keyboard = new InlineKeyboardMarkup();
        final List<List<InlineKeyboardButton>> keyboardRows = new ArrayList<>();
        var homepageKeyboardRow = homepageKeyboardRow();

        sections.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry ->
                        keyboardRows.add(
                                new ArrayList<>() {{
                                    add(
                                            button(
                                                    "" + entry.getKey() + ". " + entry.getValue(),
                                                    "/section_" + entry.getKey()
                                            )
                                    );
                                }}
                        )
                );
        keyboardRows.add(homepageKeyboardRow);
        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * Вью выбора вопросов для тестирования в пределах одной секции
     * (по 10 штук или пройти полную секцию)
     * TraineeView.TEST_QUESTIONS_CHOICE_VIEW
     */
    public SendMessage testQuestionsChoiceView(Update update, int testQuestionsAmount, String sectionName) {
        var message = "меню выбора вопросов для тестирования.\n" +
                "СЕКЦИЯ:\n" +
                "<b>%s</b>";
        var answer = messageUtil.blankAnswer(update);
        var sectionNumber = Integer.parseInt(update.getCallbackQuery().getData().split("_")[1]);
        var testQuestionChoiceViewKeyboardMarkup =
                testQuestionChoiceViewKeyboardMarkup(sectionNumber, testQuestionsAmount);

        answer.setText(String.format(message, sectionName));
        answer.setReplyMarkup(testQuestionChoiceViewKeyboardMarkup);
        answer.enableHtml(true);

        return answer;
    }

    private InlineKeyboardMarkup testQuestionChoiceViewKeyboardMarkup(int sectionNumber, int testQuestionsAmount) {
        int rows = testQuestionsAmount / 10 + (testQuestionsAmount % 10 == 0 ? 0 : 1);
        var keyboard = new InlineKeyboardMarkup();
        final List<List<InlineKeyboardButton>> keyboardRows = new ArrayList<>();
        var homepageKeyboardRow = homepageKeyboardRow();

        for (int i = 0; i < rows; i++) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            var buttonText = "ВОПРОСЫ "
                    .concat(String.valueOf(10 * i + 1))
                    .concat(" - ")
                    .concat(String.valueOf((i == rows - 1) ? testQuestionsAmount : (10 * i + 10)));
            var callbackData = "" + sectionNumber + "_" + (i * 10);

            row.add(
                    button(
                            buttonText,
                            callbackData
                    )
            );
            keyboardRows.add(row);
        }

        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(
                button(
                        "ВСЕ ВОПРОСЫ",
                        "" + sectionNumber
                )
        );
        keyboardRows.add(row);

        keyboardRows.add(homepageKeyboardRow);
        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * Вью отображения текущего вопроса для тестирования
     * TraineeView.TEST_QUESTION_VIEW
     *  TODO здесь надо будет прикрутить работу с изображениями
     */
    public ArrayList<Object> testView(Update update, CurrentTest currentTest) {
        ArrayList<Object> answer = new ArrayList<>();
        var testQuestion = testViewTestQuestion(currentTest);
        var telegramUserId = chatId(update);

        if (testQuestion.getImage() == null) {
            answer.add(testViewQuestionMessage(update, testQuestion));
        } else {
            answer.add(testViewQuestionWithPhotoMessage(update, testQuestion));
        }

        List<String> variants = testQuestion.getVariants();
        var correctAnswerIndex = -1;

        for (int i = 0; i < variants.size(); i++) {
            String variant = testViewVariantMessageText(variants, i);

            if (variant.contains(" +")) {
                correctAnswerIndex = i;
                variant = variant.replace(" +", "");
            }

            answer.add(testViewAnswerVariantMessage(update, variant));
        }

        answer.add(testViewPollMessage(telegramUserId, variants.size(), correctAnswerIndex));

        // для того чтобы сообщения удалялись автоматом
        answer.add(SendMessage.builder()
                .text("")
                .chatId(telegramUserId)
                .build());

        return answer;
    }

    private TestQuestionDTO testViewTestQuestion(CurrentTest currentTest) {
        return currentTest
                .getTestQuestions()
                .get(currentTest.getCurrentQuestionNumber());
    }

    private String testViewVariantMessageText(List<String> variants, int index) {
        return "<b><i>Вариант "
                .concat(String.valueOf(index + 1))
                .concat(".</i></b>\n")
                .concat(variants.get(index).substring(3));
    }

    // TODO здесь сделать добавление картинки, если она есть
    private SendMessage testViewQuestionMessage(Update update, TestQuestionDTO testQuestion) {
        var message = "<b><i>" + testQuestion.getQuestion() + "</i></b>";
        var answer = textMessage(update, message);

        answer.enableHtml(true);

        return answer;
    }

    private PhotoMessageDTO testViewQuestionWithPhotoMessage(Update update, TestQuestionDTO testQuestion) {
        var message = "<b><i>" + testQuestion.getQuestion() + "</i></b>";
        var telegramUserId = chatId(update);

        return new PhotoMessageDTO(
                String.valueOf(telegramUserId),
                testQuestion.getImage(),
                message,
                "HTML"
        );
    }

    private SendMessage testViewAnswerVariantMessage(Update update, String variant) {
        var answer = textMessage(update, variant);
        answer.enableHtml(true);
        return answer;
    }

    private SendPoll testViewPollMessage(long telegramUserId, int variantsListSize, int correctAnswerIndex) {
        List<String> options = new ArrayList<>();
        for (int i = 0; i < variantsListSize; i++) {
            options.add("Вариант " + (i + 1));
        }

        // Создаем и настраиваем объект SendPoll
        SendPoll sendPoll = new SendPoll();
        sendPoll.setChatId(String.valueOf(telegramUserId));
        sendPoll.setQuestion("Выберите правильный ответ:");
        sendPoll.setOptions(options);
        sendPoll.setType("quiz");
        sendPoll.setCorrectOptionId(correctAnswerIndex);
        sendPoll.setIsAnonymous(false);
        sendPoll.setAllowMultipleAnswers(false);

        return sendPoll;
    }


    /**
     * Вью отображения результатов тестирования
     * TraineeView.TEST_RESULT_VIEW
     * Для удобства, передаем строку формата x_y, где
     * x- количество вопросов,
     * y- количество правильных ответов
     */
    public SendMessage testResultView(Update update, String rate) {
        var message = "ПРОЙДЕНО ВОПРОСОВ: <b>%s</b>\n" +
                "ПРАВИЛЬНЫХ ОТВЕТОВ: <b>%s</b>\n" +
                "<b>ИШАК ТУПОЙ</b>";
        var totalQuestionsAmount = rate.split("_")[0];
        var correctAnswersAmount = rate.split("_")[1];
        var answer = messageUtil.blankAnswer(update);

        answer.setText(String.format(message, totalQuestionsAmount, correctAnswersAmount));

        var testResultViewKeyboardMarkup = testResultViewKeyboardMarkup();

        answer.setReplyMarkup(testResultViewKeyboardMarkup);
        answer.enableHtml(true);

        return answer;
    }

    private InlineKeyboardMarkup testResultViewKeyboardMarkup() {
        var keyboard = new InlineKeyboardMarkup();
        final List<List<InlineKeyboardButton>> keyboardRows = new ArrayList<>();
        var homepageKeyboardRow = homepageKeyboardRow();

        keyboardRows.add(homepageKeyboardRow);
        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * UTILS
     * */

    /**
     * Базовая инлайн-кнопка
     */
    private InlineKeyboardButton button(String text, String callbackData) {
        return InlineKeyboardButton.builder()
                .text(text)
                .callbackData(callbackData)
                .build();
    }

    /**
     * Базовое текстовое сообщение
     */
    public SendMessage textMessage(Update update, String message) {
        return SendMessage.builder()
                .chatId(chatId(update))
                .text(message)
                .build();
    }

    private long chatId(Update update) {
        return Optional.ofNullable(update)
                .map(u ->
                        u.hasMessage() ? u.getMessage().getFrom().getId() :
                                u.hasCallbackQuery() ? u.getCallbackQuery().getFrom().getId() :
                                        u.hasPollAnswer() ? u.getPollAnswer().getUser().getId() :
                                                null
                )
                .orElseThrow(() -> new IllegalArgumentException("Update пустой"));
    }

    private List<InlineKeyboardButton> homepageKeyboardRow() {
        return List.of(
                button("Главная страница", "/start")
        );
    }
}
