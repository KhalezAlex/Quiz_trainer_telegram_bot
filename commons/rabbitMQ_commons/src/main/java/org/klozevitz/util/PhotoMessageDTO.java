package org.klozevitz.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;

import java.io.ByteArrayInputStream;
import java.util.Base64;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PhotoMessageDTO {
    private String chatId;
    private String photoBase64;
    private String caption;
    private String parseMode = "HTML";

    public SendPhoto sendPhoto() {
        byte[] imageBytes = Base64.getDecoder().decode(this.photoBase64);
        InputFile photoFile = new InputFile(new ByteArrayInputStream(imageBytes), "question_image.jpg");

        return SendPhoto.builder()
                .chatId(this.chatId)
                .photo(photoFile)
                .caption(this.caption)
                .parseMode(this.parseMode)
                .build();
    }
}
