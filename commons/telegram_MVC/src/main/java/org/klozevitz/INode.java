package org.klozevitz;

import org.telegram.telegrambots.meta.api.objects.Update;

public interface INode {
    void processUpdate(Update update);
}
