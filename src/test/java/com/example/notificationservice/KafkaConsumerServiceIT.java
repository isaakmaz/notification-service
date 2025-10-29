package com.example.notificationservice;

import com.example.notificationservice.dto.EmailNotificationDto;
import com.example.notificationservice.service.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Testcontainers
class KafkaConsumerServiceIT {

    @Container
    static final KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.3.2"));

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
    }

    @MockBean
    private EmailService emailService;

    @Autowired
    private KafkaTemplate<String, EmailNotificationDto> kafkaTemplate;

    @Test
    void whenEmailNotificationEventIsSent_thenConsumerShouldReceiveAndCallEmailService() {
        // GIVEN
        String topic = "email-notifications";
        EmailNotificationDto notification = new EmailNotificationDto(
                "test@example.com",
                "Welcome!",
                "Hello, Test User!"
        );

        kafkaTemplate.send(topic, notification);

        verify(emailService, timeout(Duration.ofSeconds(5).toMillis()).times(1))
                .sendEmail(
                        notification.to(),
                        notification.subject(),
                        notification.body()
                );
    }
}