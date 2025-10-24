package org.klozevitz.services.util.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import org.json.JSONObject;
import org.klozevitz.annotations.TelegramView;
import org.klozevitz.entity.buisiness_entities.Section;
import org.klozevitz.entity.user.util.constants.AdminView;
import org.klozevitz.entity.user.util.Role;
import org.klozevitz.service.AdminService;
import org.klozevitz.service.SectionService;
import org.klozevitz.services.util.TestParser;
import org.klozevitz.telegram_views.AdminTelegramViewResolver;
import org.klozevitz.updateProcessor.filters.AbstractTelegramView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Log4j
@TelegramView(name = AdminView.RESOURCE_REQUEST_VIEW, role = Role.ADMIN)
@RequiredArgsConstructor
public class AdminResourceRequestView extends AbstractTelegramView {
    private final AdminService adminService;
    private final SectionService sectionService;
    private final TestParser parser;
    private final AdminTelegramViewResolver telegramViewResolver;

    @Value("${fileService.service.file_info.url}")
    private String tgFileInfoUrl;
    @Value("${fileService.service.file_storage.url}")
    private String tgFileStorageUrl;
    @Value("${fileService.token}")
    private String token;

    @Override
    public ArrayList<Object> processUpdate(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasDocument()) {
            return null;
        }

        SendMessage answer;
        var fileId = fileId(update);
        ResponseEntity<String> response = filePath(fileId);

        if (response.getStatusCode() == HttpStatus.OK) {
            try (BufferedReader br = fileAsBufferedReader(response)) {
                var sectionString = br.readLine();
                int sectionNumber = Integer.parseInt(sectionString.split(". ")[0]);

                if (sectionService.existsByNumber(sectionNumber)) {
                    answer = alreadyExistsSectionNotification(update);
                } else {
                    var sectionName = sectionString.replace("" + sectionNumber + ". ", "");
                    var section = Section.builder()
                            .name(sectionName)
                            .number(sectionNumber)
                            .questionsPool(new ArrayList<>())
                            .build();
                    section = sectionService.save(section);

                    var testQuestions = parser.sectionQuestions(br, sectionNumber);
                    testQuestions.forEach(section::addQuestion);

                    sectionService.save(section);
                    answer = parsedFileNotification(update);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            answer = uploadFailNotification(update);
        }

        return answerAsList(answer);
    }

    private String fileId(Update update) {
        return update
                .getMessage()
                .getDocument()
                .getFileId();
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

    private BufferedReader fileAsBufferedReader(ResponseEntity<String> response) {
        assert response.getBody() != null;
        JSONObject jsonObject = new JSONObject(response.getBody());
        String filePath = String.valueOf(
                jsonObject
                        .getJSONObject("result")
                        .getString("file_path")
        );
        byte[] fileAsByteArray = downloadFile(filePath);

        return new BufferedReader(
                new InputStreamReader(new ByteArrayInputStream(fileAsByteArray))
        );
    }

    private byte[] downloadFile(String filePath) {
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

    private SendMessage parsedFileNotification(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.RESOURCES_MANAGEMENT_VIEW);
        List<Section> allSections = sectionService.all();

        return telegramViewResolver.parsedFileNotification(update, allSections);
    }

    private SendMessage uploadFailNotification(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);

        return telegramViewResolver.uploadFailNotification(update);
    }

    private SendMessage alreadyExistsSectionNotification(Update update) {
        var telegramUserId = telegramUserId(update);
        adminService.setCurrentView(telegramUserId, AdminView.WELCOME_VIEW);

        return telegramViewResolver.alreadyExistsSectionNotification(update);
    }
}
