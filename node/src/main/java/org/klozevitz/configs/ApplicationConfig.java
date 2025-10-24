package org.klozevitz.configs;

import lombok.RequiredArgsConstructor;
import org.klozevitz.MessageUtil;
import org.klozevitz.services.main.UpdateConsumer;
import org.klozevitz.services.main.role_services.AdminNodeService;
import org.klozevitz.services.main.role_services.ManagerNodeService;
import org.klozevitz.services.main.role_services.TraineeNodeService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {
    private final ApplicationContext applicationContext;


    @Bean
    protected MessageUtil messageUtil() {
        return new MessageUtil();
    }

    @Bean
    protected UpdateConsumer updateConsumer() {
        return new UpdateConsumer(
                applicationContext.getBean("adminNodeService", AdminNodeService.class),
                applicationContext.getBean("managerNodeService", ManagerNodeService.class),
                applicationContext.getBean("traineeNodeService", TraineeNodeService.class)
        );
    }
}
