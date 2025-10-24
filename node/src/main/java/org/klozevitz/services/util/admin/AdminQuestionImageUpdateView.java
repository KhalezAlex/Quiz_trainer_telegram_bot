package org.klozevitz.services.util.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.json.JSONObject;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.buisiness_entities.TestQuestion;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.service.TestQuestionService;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Objects;

@Log4j
@TelegramView(name = AdminView.QUESTION_IMAGE_UPDATE_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminQuestionImageUpdateView extends AbstractTelegramView {
    private final AdminService adminService;
    private final TestQuestionService testQuestionService;
    private final AdminTelegramViewResolver telegramViewResolver;
    @Value("${fileService.service.file_info.url}")
    private String tgFileInfoUrl;
    @Value("${fileService.service.file_storage.url}")
    private String tgFileStorageUrl;
    @Value("${fileService.token}")
    private String token;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasMessage() && !update.getMessage().hasDocument() && !update.getMessage().hasPhoto()) {
            return null;
        }

        SendMessage answer;
        var message = update.getMessage();

        if (message.hasPhoto()) {
            answer = processPhotoUpdate(update);

            return answerAsList(answer);
        }

        if (message.hasDocument()) {
            answer = processPhotoUpdate(update);

            return answerAsList(answer);
        }

        return null;
    }

    private SendMessage processPhotoUpdate(Update update) {
        var fileId = fileId(update);
        ResponseEntity<String> response = filePath(fileId);

        if (response.getStatusCode() == HttpStatus.OK) {
            try {
                byte[] photo = downloadFile(response);
                String photoName = update.getMessage().getDocument().getFileName();
                int sectionNumber = Integer.parseInt(photoName.split("\\.")[0]);
                int questionNumber = Integer.parseInt(photoName.split("\\.")[1]);
                var testQuestion = testQuestionService
                        .findBySectionNumberAndTestQuestionNumber(sectionNumber, questionNumber);

                var imageAsString = Base64.getEncoder().encodeToString(photo);
                testQuestion.setImage(imageAsString);
                testQuestionService.save(testQuestion);

                return photoUploadNotification(update, testQuestion);
            } catch (Exception e) {
                return null;
            }
        }


        return null;
    }

    private SendMessage photoUploadNotification(Update update, TestQuestion testQuestion) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.QUESTION_UPDATE_VIEW);

        return telegramViewResolver.photoUploadNotification(update, testQuestion);
    }

    private String fileId(Update update) {
        try {
            return update
                    .getMessage()
                    .getDocument()
                    .getFileId();
        } catch (Exception e) {
            var photos = update
                    .getMessage()
                    .getPhoto();
            return photos.get(photos.size() - 1).getFileId();
        }
    }

    private ResponseEntity<String> filePath(String fileId) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> request = new HttpEntity<>(headers);

        return restTemplate.exchange(
                tgFileInfoUrl,
                HttpMethod.GET,
                request,
                String.class,
                token,
                fileId
        );
    }

    private byte[] downloadFile(ResponseEntity<String> response) {
        assert response.getBody() != null;
        JSONObject jsonObject = new JSONObject(response.getBody());
        String filePath = String.valueOf(
                jsonObject
                        .getJSONObject("result")
                        .getString("file_path")
        );
        var fileUrl = tgFileStorageUrl
                .replace("{token}", token)
                .replace("{filePath}", filePath);
        URL urlObject;
        try {
            urlObject = new URL(fileUrl);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }

        try (InputStream inputStream = urlObject.openStream()) {
            return inputStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private String fileNameFromResponse(ResponseEntity<String> response) {
        try {
            JSONObject jsonObject = new JSONObject(Objects.requireNonNull(response.getBody()));
            JSONObject result = jsonObject.getJSONObject("result");

            if (result.has("file_name")) {
                return result.getString("file_name");
            }

            // Если имени нет в ответе, генерируем из file_path
            if (result.has("file_path")) {
                String filePath = result.getString("file_path");
                return filePath.substring(filePath.lastIndexOf("/") + 1);
            }

        } catch (Exception e) {
            log.warn("Не удалось получить имя файла из ответа", e);
        }

        return "file_" + System.currentTimeMillis() + ".jpg";
    }
}
