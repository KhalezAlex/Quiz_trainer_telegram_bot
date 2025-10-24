package org.klozevitz.telegram_views;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.klozevitz.MessageUtil;
import org.klozevitz.entity.buisiness_entities.Section;
import org.klozevitz.entity.buisiness_entities.TestQuestion;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.*;

@Log4j
@Service
@RequiredArgsConstructor
public class AdminTelegramViewResolver {
    private final MessageUtil messageUtil;

    /**
     * Первое приветственное сообщение для админа
     * AdminView.WELCOME_VIEW
     */
    public SendMessage welcomeView(Update update) {
        var message = "Вы находитесь на главной странице ADMIN чат-бота.\n" +
                "Здесь вам доступно:\n";
        var answer = messageUtil.blankAnswer(update);
        var registeredWelcomeViewKeyboardMarkup =
                welcomeViewKeyboardMarkup();

        answer.setText(message);
        answer.setReplyMarkup(registeredWelcomeViewKeyboardMarkup);

        return answer;
    }

    private InlineKeyboardMarkup welcomeViewKeyboardMarkup() {
        var keyboard = new InlineKeyboardMarkup();
        var row = List.of(
                button("УПРАВЛЕНИЕ\nМЕНЕДЖЕРАМИ", "/managers_management"),
                button("УПРАВЛЕНИЕ\nМАТЕРИАЛАМИ", "/resources_management")
        );
        var keyboardRows = List.of(row);

        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * Вью управления меню
     * AdminView.RESOURCES_MANAGEMENT_VIEW
     */
    public SendMessage resourcesManagementView(Update update, List<Section> resources) {
        var message = "На этой странице Вы можете управлять методическими материалами.\n" +
                "Как только Вы добавите первый, он появится в списке.";
        var answer = messageUtil.blankAnswer(update);
        var resourcesManagementViewKeyboardMarkUp =
                resourcesManagementViewKeyboardMarkUp(resources);

        answer.setText(message);
        answer.setReplyMarkup(resourcesManagementViewKeyboardMarkUp);

        return answer;
    }

    private InlineKeyboardMarkup resourcesManagementViewKeyboardMarkUp(List<Section> resources) {
        var keyboardMarkUp = new InlineKeyboardMarkup();
        var addResourceRow = List.of(
                button("ДОБАВИТЬ СЕКЦИЮ ВОПРОСОВ", "/add_resource"),
                button("ВЫХОД", "/start")
        );

        List<List<InlineKeyboardButton>> resourcesManagementTable;

        if (!resources.isEmpty()) {
            resourcesManagementTable =
                    resourcesManagementViewKeyboardMarkUpResourcesManagementTable(resources);
            resourcesManagementTable.add(addResourceRow);
        } else {
            resourcesManagementTable =
                    List.of(addResourceRow);
        }

        keyboardMarkUp
                .setKeyboard(
                        resourcesManagementTable
                );

        return keyboardMarkUp;
    }

    private List<List<InlineKeyboardButton>> resourcesManagementViewKeyboardMarkUpResourcesManagementTable(List<Section> resources) {
        final List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        resources.forEach(e -> {
            var text = String.format("Билет %d.\n %s", e.getNumber(), e.getName());
            List<InlineKeyboardButton> row = List.of(
                    button(text, "/section_" + e.getNumber()),
                    button("X", "/delete_" + e.getId())
            );
            rows.add(row);
        });

        return rows;
    }


    /**
     * Вью запроса документа
     * AdminView.RESOURCE_REQUEST_VIEW
     */
    public SendMessage resourceRequestView(Update update) {
        var message = "Ожидание текстового документа для добавления секции вопросов.\n\n" +
                "В последствии, его можно будет легко удалить.";
        var answer = textMessage(message, update);
        var keyboard = new InlineKeyboardMarkup();
        var homePageRow = homepageKeyboardRow();

        keyboard.setKeyboard(
                List.of(homePageRow)
        );
        answer.setReplyMarkup(keyboard);

        return answer;
    }


    /**
     * Вью оповещения о невозможности загрузить файл
     * AdminView.WELCOME_VIEW
     * с сообщением о невозможности загрузить файл
     */
    public SendMessage uploadFailNotification(Update update) {
        var serviceMessage = "Бот не смог загрузить файл из-за технической ошибки.\n" +
                "Пожалуйста, попробуйте снова.";
        var answer = welcomeView(update);

        messageUtil.addServiceMessage(answer, serviceMessage);

        return answer;
    }


    /**
     * Вью оповещения о невозможности загрузить файл
     * AdminView.WELCOME_VIEW
     * с сообщением о том, что такая секция вопросов уже существует
     */
    public SendMessage alreadyExistsSectionNotification(Update update) {
        var serviceMessage = "Бот не загрузил файл из-за ошибки:\n" +
                "Эта секция вопросов уже существует!";
        var answer = welcomeView(update);

        messageUtil.addServiceMessage(answer, serviceMessage);

        return answer;
    }


    /**
     * Вью просмотра результатов загрузки ресурсов для изучения
     * AdminView.RESOURCES_MANAGEMENT_VIEW
     * с сообщением о загрузке
     */
    public SendMessage parsedFileNotification(Update update, List<Section> resources) {
        var serviceMessagePattern = "<b>Вы загрузили файл с секцией вопросов:\n%s\n" +
                "Просмотреть информацию и работать с ним Вы можете в разделе \"УПРАВЛЕНИЕ МАТЕРИАЛАМИ\"</b>";
        var sectionName = update.getMessage().getDocument().getFileName();
        var serviceMessage = String.format(serviceMessagePattern, sectionName);
        var answer = resourcesManagementView(update, resources);

        messageUtil.addServiceMessage(answer, serviceMessage);

        return answer;
    }

    /**
     * Вью выбора части вопросов внутри категории (по 10 штук)
     * AdminView.SECTION_CONTENTS_VIEW
     */

    public SendMessage sectionContentsView(Update update, int testQuestionsAmount, String sectionName) {
        var message = "ВЫБОР ВОПРОСОВ ДЛЯ РЕДАКТИРОВАНИЯ:\n" +
                "СЕКЦИЯ:\n" +
                "<b>%s</b>\n\n" +
                "Выберите из оглавления часть, в которой находится Ваш вопрос:";
        var answer = messageUtil.blankAnswer(update);
        var sectionNumber = Integer.parseInt(update.getCallbackQuery().getData().split("_")[1]);
        var sectionContentsViewKeyboardMarkup =
                sectionContentsViewKeyboardMarkup(sectionNumber, testQuestionsAmount);
        var homepageRow = homepageKeyboardRow();
        sectionContentsViewKeyboardMarkup.getKeyboard().add(homepageRow);

        answer.setText(String.format(message, sectionName));
        answer.setReplyMarkup(sectionContentsViewKeyboardMarkup);
        answer.enableHtml(true);

        return answer;
    }

    private InlineKeyboardMarkup sectionContentsViewKeyboardMarkup(int sectionNumber, int testQuestionsAmount) {
        int rows = testQuestionsAmount / 10 + (testQuestionsAmount % 10 == 0 ? 0 : 1);
        var keyboard = new InlineKeyboardMarkup();
        final List<List<InlineKeyboardButton>> keyboardRows = new ArrayList<>();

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

        List<InlineKeyboardButton> serviceRow = List.of(
                button("НАЗАД", "/section_" + sectionNumber),
                button("ДОМОЙ", "/start")
        );

        keyboard.setKeyboard(keyboardRows);

        return keyboard;
    }


    /**
     * Вью менеджмента вопросов внутри категории ПО 10 ШТУК
     * AdminView.SECTION_PART_MANAGEMENT_VIEW
     */
    public SendMessage sectionPartManagementView(Update update, List<TestQuestion> testQuestions, int sectionNumber) {
        var message = "<b><i>РЕДАКТИРОВАНИЕ ВОПРОСОВ %d.%d-%d.%d</i></b>\n\n" +
                "Нажав на вопрос, Вы сможете:\n" +
                "1) отредактировать вопрос\n" +
                "2) добавить фотографию к вопросу\n" +
                "* удалить вопрос - нажать на крестик рядом с вопросом";
        String textMessage = sectionPartManagementViewMessage(testQuestions, sectionNumber, message);

        var answer = textMessage(textMessage, update);
        var sectionPartManagementViewKeyboardMarkup =
                sectionPartManagementViewKeyboardMarkup(testQuestions, sectionNumber);

        answer.setReplyMarkup(sectionPartManagementViewKeyboardMarkup);
        answer.enableHtml(true);

        return answer;
    }

    private String sectionPartManagementViewMessage(List<TestQuestion> testQuestions, int sectionNumber, String message) {
        var intSummaryStatistics = testQuestions.stream()
                .map(TestQuestion::getNumber)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .summaryStatistics();
        var startQuestionNumber = intSummaryStatistics.getMin();
        var finishQuestionNumber = intSummaryStatistics.getMax();
        return String.format(message,
                sectionNumber,
                startQuestionNumber,
                sectionNumber,
                finishQuestionNumber);
    }

    private InlineKeyboardMarkup sectionPartManagementViewKeyboardMarkup(List<TestQuestion> testQuestions, int sectionNumber) {
        var keyboardMarkup = new InlineKeyboardMarkup();
        final List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        testQuestions.forEach(tq -> {
            var text = String.format("Вопрос %d.%d. %s", sectionNumber, tq.getNumber(), tq.getQuestion());
            List<InlineKeyboardButton> row = List.of(
                    button(text, "/question_" + tq.getId()),
                    button("X", "/delete_" + tq.getId())
            );
            keyboard.add(row);
        });

        List<InlineKeyboardButton> serviceRow = List.of(
                button("НАЗАД", "/section_" + sectionNumber),
                button("ДОМОЙ", "/start")
        );

        keyboard.add(serviceRow);

        keyboardMarkup.setKeyboard(keyboard);

        return keyboardMarkup;
    }


    /**
     * Вью редактирования вопроса
     * опции:
     * TODO 1) изменить текст
     * TODO 2) изменить варианты ответа
     * 3) изменить картинку
     * AdminView.QUESTION_UPDATE_VIEW
     */
    public SendMessage questionUpdateView(Update update, TestQuestion testQuestion) {
        var message = String.format(
                "<b><i>ВОПРОС:</i></b>\n" +
                        "%s\n" +
                        "<b><i>Что можно сделать с сообщением:</i></b>",
                testQuestion.getQuestion()
        );
        var answer = textMessage(message, update);
        var questionUpdateViewKeyboardMarkup = questionUpdateViewKeyboardMarkup(testQuestion);

        answer.setReplyMarkup(questionUpdateViewKeyboardMarkup);
        answer.enableHtml(true);

        return answer;
    }

    private InlineKeyboardMarkup questionUpdateViewKeyboardMarkup(TestQuestion testQuestion) {
        var keyboardMarkup = new InlineKeyboardMarkup();

        List<InlineKeyboardButton> changeTextRow = new ArrayList<>() {{
            add(button("ИЗМЕНИТЬ ВОПРОС", "/asd"));
        }};
        List<InlineKeyboardButton> changeVariantsRow = new ArrayList<>() {{
            add(button("ИЗМЕНИТЬ ОТВЕТЫ", "/asd"));
        }};
        List<InlineKeyboardButton> changeImageRow = new ArrayList<>() {{
            add(button("ДОБАВИТЬ/ИЗМЕНИТЬ КАРТИНКУ", "/image"));
//            add(button("ДОБАВИТЬ/ИЗМЕНИТЬ КАРТИНКУ", "/image_" + testQuestion.getId()));
        }};
        List<InlineKeyboardButton> deleteRow = new ArrayList<>() {{
            add(button("ИЗМЕНИТЬ ВОПРОС", "/delete_" + testQuestion.getId()));
        }};

        final List<List<InlineKeyboardButton>> keyboard = new ArrayList<>(List.of(
                changeTextRow,
                changeVariantsRow,
                changeImageRow,
                deleteRow,
                homepageKeyboardRow()
        ));

        keyboardMarkup.setKeyboard(keyboard);

        return keyboardMarkup;
    }


    /**
     * Вью редактирования изображения, прикрепленного к запросу
     * 1) добавление/изменение изображения
     * 2) TODO удаление изображения
     * AdminView.QUESTION_IMAGE_UPDATE_VIEW
     * */
    public SendMessage questionImageUpdateView(Update update) {
        var message = "Вы можете загрузить изображение для привязки его к вопросу";

        return textMessage(message, update);
    }


    /**
     * Вью уведомления об успешной загрузке картинки
     * Возвращает
     * AdminView.QUESTION_UPDATE_VIEW
     * с уведомлением
     * */
    public SendMessage photoUploadNotification(Update update, TestQuestion testQuestion) {
        var serviceMessagePattern = "<b>Вы загрузили картинку к вопросу</b> \n%s\n";
        var serviceMessage = String.format(serviceMessagePattern, testQuestion.getQuestion());
        var answer = questionUpdateView(update, testQuestion);
        answer.enableHtml(true);

        messageUtil.addServiceMessage(answer, serviceMessage);

        return answer;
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
    public SendMessage textMessage(String message, Update update) {
        return SendMessage.builder()
                .chatId(telegramUserId(update))
                .text(message)
                .build();
    }

    private long telegramUserId(Update update) {
        return Optional.ofNullable(update)
                .map(u ->
                        u.hasMessage() ? u.getMessage().getFrom().getId() :
                                u.hasCallbackQuery() ? u.getCallbackQuery().getFrom().getId() :
                                        u.hasPollAnswer() ? u.getPollAnswer().getUser().getId() :
                                                null
                )
                .orElseThrow(() -> new IllegalArgumentException("Update пустой"));
    }

    /**
     * Ряд, состоящий из 1 кнопки: "ГЛАВНАЯ СТРАНИЦА"
     */
    private List<InlineKeyboardButton> homepageKeyboardRow() {
        return List.of(
                button("ГЛАВНАЯ СТРАНИЦА", "/start")
        );
    }
}
